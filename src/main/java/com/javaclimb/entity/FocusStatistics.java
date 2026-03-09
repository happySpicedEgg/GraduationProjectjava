package com.javaclimb.entity;

import java.util.List;

/**
 * 专注记录统计数据
 */
public class FocusStatistics {
    private Integer totalDuration;      // 总专注时长（分钟）
    private Integer avgDuration;         // 日均专注时长（分钟）
    private Integer focusDays;           // 有专注记录的天数
    private Integer totalCount;          // 总记录条数

    // 饼图数据：各类别时长
    private Integer focusTime;           // 专注时长
    private Integer taskTime;            // 事务时长
    private Integer reasonableRestTime;  // 合理休息时长
    private Integer unreasonableRestTime; // 不合理休息时长

    // 折线图数据：近7天每日专注时长
    private List<DailyStats> weeklyStats;

    public Integer getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Integer getAvgDuration() {
        return avgDuration;
    }

    public void setAvgDuration(Integer avgDuration) {
        this.avgDuration = avgDuration;
    }

    public Integer getFocusDays() {
        return focusDays;
    }

    public void setFocusDays(Integer focusDays) {
        this.focusDays = focusDays;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getFocusTime() {
        return focusTime;
    }

    public void setFocusTime(Integer focusTime) {
        this.focusTime = focusTime;
    }

    public Integer getTaskTime() {
        return taskTime;
    }

    public void setTaskTime(Integer taskTime) {
        this.taskTime = taskTime;
    }

    public Integer getReasonableRestTime() {
        return reasonableRestTime;
    }

    public void setReasonableRestTime(Integer reasonableRestTime) {
        this.reasonableRestTime = reasonableRestTime;
    }

    public Integer getUnreasonableRestTime() {
        return unreasonableRestTime;
    }

    public void setUnreasonableRestTime(Integer unreasonableRestTime) {
        this.unreasonableRestTime = unreasonableRestTime;
    }

    public List<DailyStats> getWeeklyStats() {
        return weeklyStats;
    }

    public void setWeeklyStats(List<DailyStats> weeklyStats) {
        this.weeklyStats = weeklyStats;
    }
}
