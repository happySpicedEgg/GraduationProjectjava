package com.javaclimb.entity;

/**
 * 每日专注统计数据
 */
public class DailyStats {
    private String recordDate;  // 日期 yyyy-MM-dd
    private Integer focusDuration;   // 专注时长（分钟）
    private Integer taskDuration;   // 事务时长
    private Integer reasonableRestDuration;  // 合理休息时长
    private Integer unreasonableRestDuration; // 不合理休息时长

    public String getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(String recordDate) {
        this.recordDate = recordDate;
    }

    public Integer getFocusDuration() {
        return focusDuration;
    }

    public void setFocusDuration(Integer focusDuration) {
        this.focusDuration = focusDuration;
    }

    public Integer getTaskDuration() {
        return taskDuration;
    }

    public void setTaskDuration(Integer taskDuration) {
        this.taskDuration = taskDuration;
    }

    public Integer getReasonableRestDuration() {
        return reasonableRestDuration;
    }

    public void setReasonableRestDuration(Integer reasonableRestDuration) {
        this.reasonableRestDuration = reasonableRestDuration;
    }

    public Integer getUnreasonableRestDuration() {
        return unreasonableRestDuration;
    }

    public void setUnreasonableRestDuration(Integer unreasonableRestDuration) {
        this.unreasonableRestDuration = unreasonableRestDuration;
    }
}
