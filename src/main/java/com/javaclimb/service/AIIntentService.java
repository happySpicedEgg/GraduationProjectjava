package com.javaclimb.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.javaclimb.dto.AIIntentRequestDTO;
import com.javaclimb.dto.AIIntentResponseDTO;
import com.javaclimb.entity.BigTarget;
import com.javaclimb.entity.KeyResult;
import com.javaclimb.entity.SmallTarget;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.hutool.core.date.DateUtil.formatDate;

@Service
public class AIIntentService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model}")
    private String model;

    @Resource
    private BigTargetService bigTargetService;

    @Resource
    private SmallTargetService smallTargetService;

    @Resource
    private KeyResultService keyResultService;

    /**
     * 处理用户消息，解析意图并执行相应操作
     */
    public AIIntentResponseDTO processMessage(AIIntentRequestDTO request) {
        String userMessage = request.getMessage();
        String openid = request.getOpenid();

        // 先查询用户当前的目标信息（用于 AI 理解上下文）
        String userGoalsInfo = getUserGoalsInfo(openid);

        // 构建系统提示词
        String systemPrompt = buildSystemPrompt(userGoalsInfo);

        // 调用 DeepSeek API 获取意图
        String aiResponse = callDeepSeekAPI(systemPrompt, userMessage);

        // 解析 AI 返回的 JSON
        AIIntentResponseDTO response = parseAIResponse(aiResponse);

        // 如果是创建/更新/删除意图，执行数据库操作
        if ("create".equals(response.getIntent()) || "update".equals(response.getIntent())
            || "updateScore".equals(response.getIntent()) || "updateKeyResultTarget".equals(response.getIntent())
            || "updateKeyResultContent".equals(response.getIntent())
            || "addSubItem".equals(response.getIntent())
            || "delete".equals(response.getIntent())
            || "syncSmallGoalsEndTime".equals(response.getIntent())) {
            executeIntent(response, openid);
        }

        // 生成回复消息
        response.setReplyMessage(generateReplyMessage(response));

        return response;
    }

    /**
     * 获取用户的目标信息（用于 AI 理解上下文）
     */
    private String getUserGoalsInfo(String openid) {
        StringBuilder sb = new StringBuilder();
        sb.append("用户当前目标信息：\n");

        try {
            List<BigTarget> bigTargets = bigTargetService.findByOpenid(openid);
            if (bigTargets == null || bigTargets.isEmpty()) {
                sb.append("暂无目标\n");
            } else {
                for (BigTarget big : bigTargets) {
                    sb.append("\n【大目标】ID:").append(big.getId())
                      .append(" 名称:").append(big.getTitle())
                      .append(" 开始日期:").append(formatDate(big.getStartTime()))
                      .append(" 截止日期:").append(formatDate(big.getEndTime()))
                      .append(" 状态:").append(big.getStatus() == 1 ? "进行中" : "已完成");
                    if (big.getReview() != null && !big.getReview().isEmpty()) {
                        sb.append(" 复盘:").append(big.getReview());
                    }
                    sb.append("\n");

                    List<SmallTarget> smallTargets = smallTargetService.findByBigTargetId(big.getId());
                    if (smallTargets != null) {
                        for (SmallTarget small : smallTargets) {
                            sb.append("  【小目标】ID:").append(small.getId())
                              .append(" 名称:").append(small.getTitle())
                              .append(" 开始日期:").append(formatDate(small.getStartTime()))
                              .append(" 截止日期:").append(formatDate(small.getEndTime()))
                              .append(" 状态:").append(small.getStatus() == 1 ? "进行中" : "已完成").append("\n");

                            List<KeyResult> keyResults = keyResultService.findBySmallTargetId(small.getId());
                            if (keyResults != null) {
                                for (KeyResult kr : keyResults) {
                                    sb.append("    【关键结果】ID:").append(kr.getId())
                                      .append(" 内容:").append(kr.getContent())
                                      .append(" 进度:").append(kr.getScore()).append("/").append(kr.getScoreMax())
                                      .append(" 状态:").append(kr.getStatus() == 1 ? "进行中" : "已完成").append("\n");
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            sb.append("获取目标信息失败\n");
        }

        return sb.toString();
    }

    /**
     * 构建系统提示词 - 精简版，给 AI 更多自主判断空间
     */
    private String buildSystemPrompt(String userGoalsInfo) {
        return "你是一个目标管理助手。用户用自然语言描述他想做的事情，你需要理解他的真实意图并返回JSON。\n\n" +
                userGoalsInfo + "\n\n" +
                "当前日期是：" + new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + "\n\n" +
                "【核心原则】\n" +
                "- 仔细理解用户想做什么，根据语义判断意图，而不是死板匹配关键词\n" +
                "- 用户可能用各种说法表达同一意图，你要把它们都识别出来\n" +
                "- 如果用户想修改某个目标但没明确说\"修改\"，只说了\"不一样\"\"不对\"\"改成\"\"改成和XXX一样\"等，也要识别为修改意图\n\n" +
                "【可用意图类型】（根据用户语义选择最合适的）\n" +
                "1. create - 用户想创建新目标（之前没有这个目标）\n" +
                "2. addSubItem - 用户想在现有目标下添加子项（小目标或关键结果）\n" +
                "3. delete - 用户想删除某个目标/小目标/关键结果\n" +
                "4. update - 用户想修改大目标或小目标的标题/日期\n" +
                "5. updateScore - 用户说完成了多少、进度到多少、增加了多少等，表示更新进度\n" +
                "6. updateKeyResultContent - 用户想把关键结果的内容/名称改成别的\n" +
                "7. updateKeyResultTarget - 用户说总共多少、总目标多少，要修改目标总数\n" +
                "8. syncSmallGoalsEndTime - 用户说小目标日期和大目标不一样、要改成一样、统一日期等\n" +
                "9. chat - 只有当用户真的只是在闲聊、问候、或没有任何明确操作意图时才用\n\n" +
                "【返回格式】\n" +
                "{\"intent\": \"意图类型\", \"intentText\": \"简要说明\", \n" +
                " \"targetType\": \"bigTarget或smallTarget或keyResult\", \"targetId\": 目标ID,\n" +
                " \"keyResultId\": 关键结果ID, \"score\": 进度值, \"scoreMax\": 目标值, \"content\": 新内容,\n" +
                " \"parentTargetId\": 父目标ID, \"parentTargetType\": \"bigTarget或smallTarget\",\n" +
                " \"data\": {...}}\n" +
                "只需要传意图需要的字段，其他省略。\n\n" +
                "【重要匹配规则】\n" +
                "- 删除：用户说\"删除XXX\"\"不要XXX了\"\"去掉XXX\"都算删除，找到对应的目标ID\n" +
                "- 修改日期：用户说\"日期不对\"\"想改成和XXX一样\"\"截止日期不一样\"都是想修改日期\n" +
                "- 数字变化：用户说\"增加到\"\"改成\"+数字\"完成了\"\"做了N个\"都是更新进度\n" +
                "- 如果用户提到「第一项」「第N个」，按顺序数对应位置\n\n" +
                "【创建目标时的分数计算】\n" +
                "- 如果用户说\"每日X小时/分钟\"，按周期天数×每日时长计算\n" +
                "- 如果用户说\"20套\"\"150分\"等明确数字，直接用\n" +
                "- 无法确定时默认 scoreMax = 10\n\n" +
                "- 只返回JSON，不要返回其他内容";
    }

    /**
     * 调用 DeepSeek API
     */
    private String callDeepSeekAPI(String systemPrompt, String userMessage) {
        try {
            cn.hutool.http.HttpRequest request = cn.hutool.http.HttpRequest.post(baseUrl + "/v1/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json");

            JSONObject body = new JSONObject();
            body.set("model", model);
            body.set("messages", new JSONArray().set(new JSONObject().set("role", "system").set("content", systemPrompt))
                    .set(new JSONObject().set("role", "user").set("content", userMessage)));

            // 开启深度思考模式
            JSONObject thinking = new JSONObject();
            thinking.set("type", "disabled");
            body.set("thinking", thinking);

            // 打印请求体日志（调试用）
            System.out.println("========== AI 请求体 ==========");
            System.out.println(body.toString());
            System.out.println("==============================");

            String response = request.body(body.toString()).execute().body();
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    /**
     * 解析 AI 返回的 JSON
     */
    private AIIntentResponseDTO parseAIResponse(String aiResponse) {
        AIIntentResponseDTO response = new AIIntentResponseDTO();

        try {
            JSONObject json = JSONUtil.parseObj(aiResponse);

            // 检查是否有错误
            if (json.containsKey("error")) {
                response.setIntent("error");
                response.setIntentText("AI调用失败: " + json.getStr("error"));
                return response;
            }

            // 解析 choices[0].message.content
            if (json.containsKey("choices")) {
                JSONArray choices = json.getJSONArray("choices");
                if (choices.size() > 0) {
                    JSONObject message = choices.getJSONObject(0).getJSONObject("message");
                    String content = message.getStr("content");

                    // 提取 JSON（可能包含在 ```json ``` 中）
                    content = extractJSON(content);

                    JSONObject data = JSONUtil.parseObj(content);
                    response.setIntent(data.getStr("intent"));
                    response.setIntentText(data.getStr("intentText"));

                    // 解析 data 部分
                    if (data.containsKey("data")) {
                        JSONObject intentData = data.getJSONObject("data");
                        AIIntentResponseDTO.IntentData intentDataObj = new AIIntentResponseDTO.IntentData();

                        // 解析大目标
                        if (intentData.containsKey("bigTarget")) {
                            JSONObject bigTargetJson = intentData.getJSONObject("bigTarget");
                            AIIntentResponseDTO.BigTargetInfo bigTargetInfo = new AIIntentResponseDTO.BigTargetInfo();
                            bigTargetInfo.setTitle(bigTargetJson.getStr("title"));
                            bigTargetInfo.setStartTime(parseDate(bigTargetJson.getStr("startTime")));
                            bigTargetInfo.setEndTime(parseDate(bigTargetJson.getStr("endTime")));
                            intentDataObj.setBigTarget(bigTargetInfo);
                        }

                        // 解析小目标列表
                        if (intentData.containsKey("smallTargets")) {
                            JSONArray smallTargetsJson = intentData.getJSONArray("smallTargets");
                            List<AIIntentResponseDTO.SmallTargetInfo> smallTargets = new ArrayList<>();
                            for (int i = 0; i < smallTargetsJson.size(); i++) {
                                JSONObject stJson = smallTargetsJson.getJSONObject(i);
                                AIIntentResponseDTO.SmallTargetInfo stInfo = new AIIntentResponseDTO.SmallTargetInfo();
                                stInfo.setTitle(stJson.getStr("title"));

                                if (stJson.containsKey("keyResults")) {
                                    JSONArray krJson = stJson.getJSONArray("keyResults");
                                    List<Object> keyResults = new ArrayList<>();
                                    for (int j = 0; j < krJson.size(); j++) {
                                        // 支持两种格式：字符串 "内容" 或对象 {"content": "内容", "scoreMax": 20}
                                        Object krItem = krJson.get(j);
                                        keyResults.add(krItem);
                                    }
                                    stInfo.setKeyResults(keyResults);
                                }
                                smallTargets.add(stInfo);
                            }
                            intentDataObj.setSmallTargets(smallTargets);
                        }

                        response.setData(intentDataObj);
                    }

                    // 解析 replyMessage
                    if (data.containsKey("replyMessage")) {
                        response.setReplyMessage(data.getStr("replyMessage"));
                    }

                    // 解析 updateScore 相关字段 - 可能在顶层或 data 对象中
                    if (data.containsKey("keyResultId")) {
                        response.setKeyResultId(data.getInt("keyResultId"));
                    }
                    if (data.containsKey("score")) {
                        response.setScore(data.getInt("score"));
                    }
                    if (data.containsKey("scoreMax")) {
                        response.setScoreMax(data.getInt("scoreMax"));
                    }
                    if (data.containsKey("content")) {
                        response.setContent(data.getStr("content"));
                    }

                    // 解析 addSubItem 相关字段 - 父目标ID和类型
                    if (data.containsKey("parentTargetId")) {
                        response.setParentTargetId(data.getInt("parentTargetId"));
                    }
                    if (data.containsKey("parentTargetType")) {
                        response.setParentTargetType(data.getStr("parentTargetType"));
                    }

                    // 解析 update 相关字段 - 目标类型和ID
                    if (data.containsKey("targetType")) {
                        response.setTargetType(data.getStr("targetType"));
                    }
                    if (data.containsKey("targetId")) {
                        response.setTargetId(data.getInt("targetId"));
                    }

                    // 解析 data 部分
                    if (data.containsKey("data")) {
                        JSONObject intentData = data.getJSONObject("data");
                        AIIntentResponseDTO.IntentData intentDataObj = new AIIntentResponseDTO.IntentData();

                        // 解析大目标
                        if (intentData.containsKey("bigTarget")) {
                            JSONObject bigTargetJson = intentData.getJSONObject("bigTarget");
                            AIIntentResponseDTO.BigTargetInfo bigTargetInfo = new AIIntentResponseDTO.BigTargetInfo();
                            bigTargetInfo.setTitle(bigTargetJson.getStr("title"));
                            bigTargetInfo.setStartTime(parseDate(bigTargetJson.getStr("startTime")));
                            bigTargetInfo.setEndTime(parseDate(bigTargetJson.getStr("endTime")));
                            intentDataObj.setBigTarget(bigTargetInfo);
                        }

                        // 解析单个更新用的小目标（用于更新小目标名称/日期）
                        if (intentData.containsKey("smallTarget")) {
                            JSONObject smallTargetJson = intentData.getJSONObject("smallTarget");
                            AIIntentResponseDTO.SmallTargetInfo smallTargetInfo = new AIIntentResponseDTO.SmallTargetInfo();
                            smallTargetInfo.setTitle(smallTargetJson.getStr("title"));
                            smallTargetInfo.setStartTime(parseDate(smallTargetJson.getStr("startTime")));
                            smallTargetInfo.setEndTime(parseDate(smallTargetJson.getStr("endTime")));
                            intentDataObj.setSmallTarget(smallTargetInfo);
                        }

                        // 解析小目标列表
                        if (intentData.containsKey("smallTargets")) {
                            JSONArray smallTargetsJson = intentData.getJSONArray("smallTargets");
                            List<AIIntentResponseDTO.SmallTargetInfo> smallTargets = new ArrayList<>();
                            for (int i = 0; i < smallTargetsJson.size(); i++) {
                                JSONObject stJson = smallTargetsJson.getJSONObject(i);
                                AIIntentResponseDTO.SmallTargetInfo stInfo = new AIIntentResponseDTO.SmallTargetInfo();
                                stInfo.setTitle(stJson.getStr("title"));

                                if (stJson.containsKey("keyResults")) {
                                    JSONArray krJson = stJson.getJSONArray("keyResults");
                                    List<Object> keyResults = new ArrayList<>();
                                    for (int j = 0; j < krJson.size(); j++) {
                                        Object krItem = krJson.get(j);
                                        keyResults.add(krItem);
                                    }
                                    stInfo.setKeyResults(keyResults);
                                }
                                smallTargets.add(stInfo);
                            }
                            intentDataObj.setSmallTargets(smallTargets);
                        }

                        response.setData(intentDataObj);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setIntent("error");
            response.setIntentText("解析AI响应失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 从 AI 返回中提取 JSON
     */
    private String extractJSON(String content) {
        // 尝试提取 ```json ``` 包裹的 JSON
        Pattern pattern = Pattern.compile("```json\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        // 尝试提取 ``` 包裹的 JSON
        pattern = Pattern.compile("```\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);
        matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return content;
    }

    /**
     * 解析日期字符串
     */
    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 执行意图（创建/更新目标）
     */
    private void executeIntent(AIIntentResponseDTO response, String openid) {
        // 先处理 updateScore 和 updateKeyResultTarget 意图，它们不需要 bigTarget
        if ("updateScore".equals(response.getIntent())) {
            // 更新关键结果当前进度
            Integer keyResultId = response.getKeyResultId();
            Integer score = response.getScore();
            Integer scoreMax = response.getScoreMax();

            if (keyResultId != null) {
                KeyResult keyResult = keyResultService.findById(keyResultId);
                if (keyResult != null) {
                    if (score != null) {
                        keyResult.setScore(score);
                    }
                    if (scoreMax != null) {
                        keyResult.setScoreMax(scoreMax);
                    }
                    // 如果分数达到总分，自动标记为完成
                    if (score != null && scoreMax != null && score >= scoreMax) {
                        keyResult.setStatus(2); // 已完成
                    }
                    keyResultService.update(keyResult);
                    response.setIntentText("已更新关键结果进度: " + score + "/" + scoreMax);
                }
            }
            return;
        } else if ("updateKeyResultTarget".equals(response.getIntent())) {
            // 更新关键结果目标值（总分）
            Integer keyResultId = response.getKeyResultId();
            Integer scoreMax = response.getScoreMax();

            if (keyResultId != null && scoreMax != null) {
                KeyResult keyResult = keyResultService.findById(keyResultId);
                if (keyResult != null) {
                    keyResult.setScoreMax(scoreMax);
                    // 如果当前进度已达到新目标，自动标记为完成
                    if (keyResult.getScore() != null && keyResult.getScore() >= scoreMax) {
                        keyResult.setStatus(2); // 已完成
                    }
                    keyResultService.update(keyResult);
                    response.setIntentText("已将关键结果目标值更新为: " + scoreMax);
                }
            }
            return;
        } else if ("updateKeyResultContent".equals(response.getIntent())) {
            // 更新关键结果内容（名称）
            Integer keyResultId = response.getKeyResultId();
            String content = response.getContent();
            Integer score = response.getScore();
            Integer scoreMax = response.getScoreMax();

            if (keyResultId != null) {
                KeyResult keyResult = keyResultService.findById(keyResultId);
                if (keyResult != null) {
                    boolean updated = false;
                    StringBuilder updateInfo = new StringBuilder();

                    // 更新名称
                    if (content != null && !content.isEmpty()) {
                        keyResult.setContent(content);
                        updated = true;
                    }

                    // 更新当前进度
                    if (score != null) {
                        keyResult.setScore(score);
                        updated = true;
                    }

                    // 更新目标值
                    if (scoreMax != null) {
                        keyResult.setScoreMax(scoreMax);
                        updated = true;
                    }

                    // 如果分数达到总分，自动标记为完成
                    if (score != null && scoreMax != null && score >= scoreMax) {
                        keyResult.setStatus(2); // 已完成
                    }

                    if (updated) {
                        keyResultService.update(keyResult);
                        response.setIntentText("已更新关键结果信息");
                    }
                }
            }
            return;
        } else if ("addSubItem".equals(response.getIntent())) {
            // 在已有目标下添加子项
            AIIntentResponseDTO.IntentData data = response.getData();
            if (data == null) {
                return;
            }

            // 兼容 AI 可能用 targetId 来指定父目标
            String parentTargetType = response.getParentTargetType();
            Integer parentTargetId = response.getParentTargetId();
            if (parentTargetId == null) {
                parentTargetId = response.getTargetId();
            }
            // 如果没指定类型但有 ID，尝试推断类型
            if (parentTargetType == null && parentTargetId != null) {
                // 查一下这个 ID 是大目标还是小目标
                BigTarget bt = bigTargetService.findById(parentTargetId);
                if (bt != null) {
                    parentTargetType = "bigTarget";
                } else {
                    SmallTarget st = smallTargetService.findById(parentTargetId);
                    if (st != null) {
                        parentTargetType = "smallTarget";
                    }
                }
            }

            if (parentTargetId == null || parentTargetType == null) {
                return;
            }

            if ("bigTarget".equals(parentTargetType)) {
                // 添加小目标到大目标下
                if (data.getSmallTargets() != null) {
                    for (AIIntentResponseDTO.SmallTargetInfo stInfo : data.getSmallTargets()) {
                        SmallTarget smallTarget = new SmallTarget();
                        smallTarget.setOpenid(openid);
                        smallTarget.setBigTargetId(parentTargetId);
                        smallTarget.setTitle(stInfo.getTitle());
                        // 获取大目标的日期作为小目标的日期
                        BigTarget bigTarget = bigTargetService.findById(parentTargetId);
                        if (bigTarget != null) {
                            smallTarget.setStartTime(bigTarget.getStartTime());
                            smallTarget.setEndTime(bigTarget.getEndTime());
                        }
                        smallTarget.setStatus(1);
                        smallTarget.setCreateTime(new Date());

                        smallTargetService.add(smallTarget);

                        // 创建关键结果
                        if (stInfo.getKeyResults() != null) {
                            for (Object krItem : stInfo.getKeyResults()) {
                                KeyResult keyResult = new KeyResult();
                                keyResult.setOpenid(openid);
                                keyResult.setSmallTargetId(smallTarget.getId());
                                keyResult.setStatus(1);
                                keyResult.setScore(0);
                                keyResult.setScoreMax(10);
                                keyResult.setCreateTime(new Date());

                                if (krItem instanceof String) {
                                    keyResult.setContent((String) krItem);
                                } else if (krItem instanceof JSONObject) {
                                    JSONObject krJson = (JSONObject) krItem;
                                    keyResult.setContent(krJson.getStr("content"));
                                    if (krJson.containsKey("scoreMax")) {
                                        keyResult.setScoreMax(krJson.getInt("scoreMax"));
                                    }
                                }

                                keyResultService.add(keyResult);
                            }
                        }
                    }
                    response.setIntentText("已在大目标下添加 " + data.getSmallTargets().size() + " 个小目标");
                }
            } else if ("smallTarget".equals(parentTargetType)) {
                // 添加关键结果到小目标下
                if (data.getSmallTargets() != null && !data.getSmallTargets().isEmpty()) {
                    // 对于小目标下的添加，smallTargets 实际是关键结果
                    AIIntentResponseDTO.SmallTargetInfo stInfo = data.getSmallTargets().get(0);
                    if (stInfo.getKeyResults() != null) {
                        for (Object krItem : stInfo.getKeyResults()) {
                            KeyResult keyResult = new KeyResult();
                            keyResult.setOpenid(openid);
                            keyResult.setSmallTargetId(parentTargetId);
                            keyResult.setStatus(1);
                            keyResult.setScore(0);
                            keyResult.setScoreMax(10);
                            keyResult.setCreateTime(new Date());

                            if (krItem instanceof String) {
                                keyResult.setContent((String) krItem);
                            } else if (krItem instanceof JSONObject) {
                                JSONObject krJson = (JSONObject) krItem;
                                keyResult.setContent(krJson.getStr("content"));
                                if (krJson.containsKey("scoreMax")) {
                                    keyResult.setScoreMax(krJson.getInt("scoreMax"));
                                }
                            }

                            keyResultService.add(keyResult);
                        }
                        response.setIntentText("已在小目标下添加 " + stInfo.getKeyResults().size() + " 个关键结果");
                    }
                }
            }
            return;
        }

        // 处理 update 意图 - 更新大目标或小目标的信息
        if ("update".equals(response.getIntent())) {
            String targetType = response.getTargetType();
            Integer targetId = response.getTargetId();
            AIIntentResponseDTO.IntentData data = response.getData();

            if (targetId == null || targetType == null) {
                return;
            }

            if ("bigTarget".equals(targetType)) {
                BigTarget bigTarget = bigTargetService.findById(targetId);
                if (bigTarget != null && data != null && data.getBigTarget() != null) {
                    AIIntentResponseDTO.BigTargetInfo bigTargetInfo = data.getBigTarget();
                    if (bigTargetInfo.getTitle() != null && !bigTargetInfo.getTitle().isEmpty()) {
                        bigTarget.setTitle(bigTargetInfo.getTitle());
                    }
                    if (bigTargetInfo.getStartTime() != null) {
                        bigTarget.setStartTime(bigTargetInfo.getStartTime());
                    }
                    if (bigTargetInfo.getEndTime() != null) {
                        bigTarget.setEndTime(bigTargetInfo.getEndTime());
                    }
                    bigTargetService.update(bigTarget);
                    response.setIntentText("已更新大目标信息");
                }
            } else if ("smallTarget".equals(targetType)) {
                SmallTarget smallTarget = smallTargetService.findById(targetId);
                if (smallTarget != null && data != null) {
                    // 支持从 data.smallTarget 或 data.bigTarget 获取小目标信息
                    AIIntentResponseDTO.SmallTargetInfo smallTargetInfo = null;
                    if (data.getSmallTarget() != null) {
                        smallTargetInfo = data.getSmallTarget();
                    } else if (data.getBigTarget() != null) {
                        // 兼容旧格式：复用 BigTargetInfo 来传递小目标的信息
                        AIIntentResponseDTO.BigTargetInfo bigTargetInfo = data.getBigTarget();
                        smallTargetInfo = new AIIntentResponseDTO.SmallTargetInfo();
                        smallTargetInfo.setTitle(bigTargetInfo.getTitle());
                        smallTargetInfo.setStartTime(bigTargetInfo.getStartTime());
                        smallTargetInfo.setEndTime(bigTargetInfo.getEndTime());
                    }

                    if (smallTargetInfo != null) {
                        if (smallTargetInfo.getTitle() != null && !smallTargetInfo.getTitle().isEmpty()) {
                            smallTarget.setTitle(smallTargetInfo.getTitle());
                        }
                        if (smallTargetInfo.getStartTime() != null) {
                            smallTarget.setStartTime(smallTargetInfo.getStartTime());
                        }
                        if (smallTargetInfo.getEndTime() != null) {
                            smallTarget.setEndTime(smallTargetInfo.getEndTime());
                        }
                        smallTargetService.update(smallTarget);
                        response.setIntentText("已更新小目标信息");
                    }
                }
            }
            return;
        }

        // 处理 delete 意图 - 删除大目标、小目标或关键结果
        if ("delete".equals(response.getIntent())) {
            String targetType = response.getTargetType();
            Integer targetId = response.getTargetId();

            System.out.println("========== 执行删除操作 ==========");
            System.out.println("targetType: " + targetType);
            System.out.println("targetId: " + targetId);
            System.out.println("=================================");

            if (targetId == null || targetType == null) {
                System.out.println("删除失败：targetId 或 targetType 为空");
                return;
            }

            if ("bigTarget".equals(targetType)) {
                // 删除大目标（会级联删除小目标和关键结果）
                bigTargetService.delete(targetId);
                response.setIntentText("已删除大目标");
            } else if ("smallTarget".equals(targetType)) {
                // 删除小目标（会级联删除关键结果）
                smallTargetService.delete(targetId);
                response.setIntentText("已删除小目标");
            } else if ("keyResult".equals(targetType)) {
                // 删除关键结果
                keyResultService.delete(targetId);
                response.setIntentText("已删除关键结果");
            } else {
                System.out.println("删除失败：未知的 targetType: " + targetType);
            }
            return;
        }

        // 处理 syncSmallGoalsEndTime 意图 - 将某大目标下所有小目标截止日期改为与大目标一致
        if ("syncSmallGoalsEndTime".equals(response.getIntent())) {
            System.out.println("========== syncSmallGoalsEndTime 处理 ==========");
            System.out.println("parentTargetId: " + response.getParentTargetId());
            System.out.println("targetId: " + response.getTargetId());
            System.out.println("targetType: " + response.getTargetType());
            // 兼容 AI 用 targetId 或 parentTargetId 来指定大目标 ID
            Integer bigTargetId = response.getParentTargetId();
            if (bigTargetId == null) {
                bigTargetId = response.getTargetId();
            }
            System.out.println("最终使用的 bigTargetId: " + bigTargetId);
            System.out.println("==========================================");
            if (bigTargetId != null) {
                BigTarget bigTarget = bigTargetService.findById(bigTargetId);
                if (bigTarget != null) {
                    java.util.Date bigEndTime = bigTarget.getEndTime();
                    List<SmallTarget> smallTargets = smallTargetService.findByBigTargetId(bigTargetId);
                    if (smallTargets != null && !smallTargets.isEmpty()) {
                        for (SmallTarget st : smallTargets) {
                            st.setEndTime(bigEndTime);
                            smallTargetService.update(st);
                        }
                        response.setIntentText("已将该大目标下 " + smallTargets.size() + " 个小目标的截止日期统一为 " + formatDate(bigEndTime));
                    } else {
                        response.setIntentText("该大目标下暂无小目标");
                    }
                }
            }
            return;
        }

        // create 意图需要 bigTarget
        AIIntentResponseDTO.IntentData data = response.getData();
        if (data == null || data.getBigTarget() == null) {
            return;
        }

        if ("create".equals(response.getIntent())) {
            // 创建大目标
            BigTarget bigTarget = new BigTarget();
            bigTarget.setOpenid(openid);
            bigTarget.setTitle(data.getBigTarget().getTitle());
            bigTarget.setStartTime(data.getBigTarget().getStartTime());
            bigTarget.setEndTime(data.getBigTarget().getEndTime());
            bigTarget.setStatus(1); // 进行中
            bigTarget.setCreateTime(new Date());

            bigTargetService.add(bigTarget);

            // 创建小目标
            if (data.getSmallTargets() != null) {
                for (AIIntentResponseDTO.SmallTargetInfo stInfo : data.getSmallTargets()) {
                    SmallTarget smallTarget = new SmallTarget();
                    smallTarget.setOpenid(openid);
                    smallTarget.setBigTargetId(bigTarget.getId());
                    smallTarget.setTitle(stInfo.getTitle());
                    smallTarget.setStartTime(data.getBigTarget().getStartTime());
                    smallTarget.setEndTime(data.getBigTarget().getEndTime());
                    smallTarget.setStatus(1);
                    smallTarget.setCreateTime(new Date());

                    smallTargetService.add(smallTarget);

                    // 创建关键结果
                    if (stInfo.getKeyResults() != null) {
                        for (Object krItem : stInfo.getKeyResults()) {
                            KeyResult keyResult = new KeyResult();
                            keyResult.setOpenid(openid);
                            keyResult.setSmallTargetId(smallTarget.getId());
                            keyResult.setStatus(1);
                            keyResult.setScore(0);
                            keyResult.setScoreMax(10); // 默认值
                            keyResult.setCreateTime(new Date());

                            // 支持两种格式：字符串 "内容" 或对象 {"content": "内容", "scoreMax": 20}
                            if (krItem instanceof String) {
                                keyResult.setContent((String) krItem);
                            } else if (krItem instanceof JSONObject) {
                                JSONObject krJson = (JSONObject) krItem;
                                keyResult.setContent(krJson.getStr("content"));
                                if (krJson.containsKey("scoreMax")) {
                                    keyResult.setScoreMax(krJson.getInt("scoreMax"));
                                }
                            }

                            keyResultService.add(keyResult);
                        }
                    }
                }
            }
        }
    }

    /**
     * 生成回复消息
     */
    private String generateReplyMessage(AIIntentResponseDTO response) {
        if (response.getReplyMessage() != null && !response.getReplyMessage().isEmpty()) {
            return response.getReplyMessage();
        }

        String intent = response.getIntent();
        StringBuilder sb = new StringBuilder();

        switch (intent) {
            case "create":
                if (response.getData() != null && response.getData().getBigTarget() != null) {
                    sb.append("✅ 已成功创建目标！\n\n");
                    sb.append("【大目标】").append(response.getData().getBigTarget().getTitle()).append("\n");
                    sb.append("【时间】").append(response.getData().getBigTarget().getStartTime())
                      .append(" 至 ").append(response.getData().getBigTarget().getEndTime()).append("\n");
                    if (response.getData().getSmallTargets() != null && !response.getData().getSmallTargets().isEmpty()) {
                        sb.append("【小目标】共").append(response.getData().getSmallTargets().size()).append("个：\n");
                        for (int i = 0; i < response.getData().getSmallTargets().size(); i++) {
                            AIIntentResponseDTO.SmallTargetInfo st = response.getData().getSmallTargets().get(i);
                            sb.append("  ").append(i + 1).append(". ").append(st.getTitle());
                            if (st.getKeyResults() != null && !st.getKeyResults().isEmpty()) {
                                sb.append(" (").append(st.getKeyResults().size()).append("个关键结果)");
                            }
                            sb.append("\n");
                        }
                    }
                    sb.append("\n💡 您可以在目标列表中查看和管理这些目标。");
                } else {
                    sb.append("已为您创建目标");
                }
                return sb.toString();

            case "syncSmallGoalsEndTime":
                sb.append("✏️ 已统一小目标截止日期\n\n");
                if (response.getIntentText() != null) {
                    sb.append(response.getIntentText());
                }
                return sb.toString();

            case "update":
                sb.append("✏️ 已更新目标信息！\n\n");
                if (response.getData() != null && response.getData().getBigTarget() != null) {
                    sb.append("【目标】").append(response.getData().getBigTarget().getTitle()).append("\n");
                }
                if (response.getIntentText() != null) {
                    sb.append("【修改内容】").append(response.getIntentText()).append("\n");
                }
                sb.append("\n✅ 修改已保存。");
                return sb.toString();

            case "delete":
                sb.append("🗑️ 删除确认\n\n");
                if (response.getIntentText() != null) {
                    sb.append(response.getIntentText()).append("\n");
                }
                sb.append("目标已删除。");
                return sb.toString();

            case "updateScore":
                sb.append("📝 进度更新\n\n");
                if (response.getKeyResultId() != null && response.getScore() != null && response.getScoreMax() != null) {
                    sb.append("【当前进度】").append(response.getScore()).append("/").append(response.getScoreMax()).append("\n");
                    int percent = (int) ((response.getScore() * 100.0) / response.getScoreMax());
                    sb.append("【完成度】").append(percent).append("%\n\n");
                    if (response.getScore() >= response.getScoreMax()) {
                        sb.append("🎉 恭喜！此关键结果已完成！");
                    } else {
                        sb.append("💪 再接再厉，继续加油！");
                    }
                } else {
                    sb.append("已更新进度");
                }
                return sb.toString();

            case "updateKeyResultTarget":
                sb.append("🎯 目标值更新\n\n");
                if (response.getKeyResultId() != null && response.getScoreMax() != null) {
                    sb.append("【新目标值】").append(response.getScoreMax()).append("\n");
                    sb.append("\n✅ 目标值已更新！");
                } else {
                    sb.append("已更新目标值");
                }
                return sb.toString();

            case "addSubItem":
                sb.append("✅ 已成功添加子项！\n\n");
                if (response.getIntentText() != null) {
                    sb.append(response.getIntentText()).append("\n");
                }
                sb.append("\n💡 您可以在目标列表中查看和管理。");
                return sb.toString();

            case "chat":
                return response.getIntentText() != null ? response.getIntentText() : "有什么可以帮助您的吗？";

            default:
                // 如果有 intentText（AI 给出的对话式回复），则使用它
                if (response.getIntentText() != null && !response.getIntentText().isEmpty()) {
                    return response.getIntentText();
                }
                // 如果没有识别出意图，给出友好的引导
                return "抱歉，我没能理解您的意思。\n\n💡 您可以尝试：\n" +
                       "• 告诉我您想创建什么目标（如\"我要学英语\"）\n" +
                       "• 让我帮您查看或更新目标进度\n" +
                       "• 或者直接和我聊聊天~";
        }
    }
}
