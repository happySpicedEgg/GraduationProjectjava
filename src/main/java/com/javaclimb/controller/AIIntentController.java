package com.javaclimb.controller;

import com.javaclimb.common.Result;
import com.javaclimb.dto.AIIntentRequestDTO;
import com.javaclimb.dto.AIIntentResponseDTO;
import com.javaclimb.service.AIIntentService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/ai")
public class AIIntentController {

    @Resource
    private AIIntentService aiIntentService;

    /**
     * 处理用户发送的消息
     * 前端调用此接口，传入用户的 openid 和消息内容
     */
    @PostMapping("/chat")
    public Result<AIIntentResponseDTO> chat(@RequestBody AIIntentRequestDTO request) {
        try {
            AIIntentResponseDTO response = aiIntentService.processMessage(request);
            return Result.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "处理消息失败: " + e.getMessage());
        }
    }
}
