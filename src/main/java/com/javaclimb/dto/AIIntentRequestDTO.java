package com.javaclimb.dto;

import java.util.List;

/**
 * AI 意图解析请求DTO - 前端发送给后端
 */
public class AIIntentRequestDTO {
    /**
     * 用户openid
     */
    private String openid;

    /**
     * 用户消息
     */
    private String message;

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
