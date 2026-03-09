package com.javaclimb.dto;

import java.util.Date;
import java.util.List;

/**
 * AI 意图解析响应DTO - 后端返回给前端
 */
public class AIIntentResponseDTO {
    /**
     * 意图类型：create(创建目标), update(更新目标), query(查询), chat(普通聊天),
     * updateScore(更新关键结果当前进度), updateKeyResultTarget(更新关键结果目标值),
     * addSubItem(在已有目标下添加子项)
     */
    private String intent;

    /**
     * 意图说明
     */
    private String intentText;

    /**
     * 解析的数据
     */
    private IntentData data;

    /**
     * AI 回复消息（非结构化）
     */
    private String replyMessage;

    /**
     * 更新关键结果时使用 - 关键结果ID
     */
    private Integer keyResultId;

    /**
     * 更新分数时的当前值（进度）
     */
    private Integer score;

    /**
     * 更新分数时的目标值（总分）
     */
    private Integer scoreMax;

    /**
     * 关键结果内容（用于修改关键结果名称）
     */
    private String content;

    /**
     * 添加子项时的父目标ID
     */
    private Integer parentTargetId;

    /**
     * 添加子项时的父目标类型：bigTarget 或 smallTarget
     */
    private String parentTargetType;

    /**
     * 更新目标时的目标类型：bigTarget 或 smallTarget
     */
    private String targetType;

    /**
     * 更新目标时的目标ID
     */
    private Integer targetId;

    /**
     * 状态：1=进行中, 2=已完成（用于 updateStatus）
     */
    private Integer status;

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getIntentText() {
        return intentText;
    }

    public void setIntentText(String intentText) {
        this.intentText = intentText;
    }

    public IntentData getData() {
        return data;
    }

    public void setData(IntentData data) {
        this.data = data;
    }

    public String getReplyMessage() {
        return replyMessage;
    }

    public void setReplyMessage(String replyMessage) {
        this.replyMessage = replyMessage;
    }

    public Integer getKeyResultId() {
        return keyResultId;
    }

    public void setKeyResultId(Integer keyResultId) {
        this.keyResultId = keyResultId;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getScoreMax() {
        return scoreMax;
    }

    public void setScoreMax(Integer scoreMax) {
        this.scoreMax = scoreMax;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getParentTargetId() {
        return parentTargetId;
    }

    public void setParentTargetId(Integer parentTargetId) {
        this.parentTargetId = parentTargetId;
    }

    public String getParentTargetType() {
        return parentTargetType;
    }

    public void setParentTargetType(String parentTargetType) {
        this.parentTargetType = parentTargetType;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public Integer getTargetId() {
        return targetId;
    }

    public void setTargetId(Integer targetId) {
        this.targetId = targetId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 意图数据内部类
     */
    public static class IntentData {
        /**
         * 大目标信息
         */
        private BigTargetInfo bigTarget;

        /**
         * 小目标信息（用于更新小目标时）
         */
        private SmallTargetInfo smallTarget;

        /**
         * 小目标列表
         */
        private List<SmallTargetInfo> smallTargets;

        public BigTargetInfo getBigTarget() {
            return bigTarget;
        }

        public void setBigTarget(BigTargetInfo bigTarget) {
            this.bigTarget = bigTarget;
        }

        public SmallTargetInfo getSmallTarget() {
            return smallTarget;
        }

        public void setSmallTarget(SmallTargetInfo smallTarget) {
            this.smallTarget = smallTarget;
        }

        public List<SmallTargetInfo> getSmallTargets() {
            return smallTargets;
        }

        public void setSmallTargets(List<SmallTargetInfo> smallTargets) {
            this.smallTargets = smallTargets;
        }
    }

    /**
     * 大目标信息
     */
    public static class BigTargetInfo {
        /**
         * 大目标名称
         */
        private String title;

        /**
         * 开始日期
         */
        private Date startTime;

        /**
         * 结束日期
         */
        private Date endTime;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Date getStartTime() {
            return startTime;
        }

        public void setStartTime(Date startTime) {
            this.startTime = startTime;
        }

        public Date getEndTime() {
            return endTime;
        }

        public void setEndTime(Date endTime) {
            this.endTime = endTime;
        }
    }

    /**
     * 小目标信息
     */
    public static class SmallTargetInfo {
        /**
         * 小目标名称
         */
        private String title;

        /**
         * 开始时间
         */
        private Date startTime;

        /**
         * 结束时间
         */
        private Date endTime;

        /**
         * 关键结果列表（支持两种格式：1. 字符串列表 ["内容1", "内容2"]；2. 对象列表 [{"content": "内容1", "scoreMax": 10}, ...]）
         */
        private List<Object> keyResults;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Date getStartTime() {
            return startTime;
        }

        public void setStartTime(Date startTime) {
            this.startTime = startTime;
        }

        public Date getEndTime() {
            return endTime;
        }

        public void setEndTime(Date endTime) {
            this.endTime = endTime;
        }

        public List<Object> getKeyResults() {
            return keyResults;
        }

        public void setKeyResults(List<Object> keyResults) {
            this.keyResults = keyResults;
        }
    }
}
