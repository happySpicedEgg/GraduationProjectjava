package com.javaclimb.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.common.ResultCode;
import com.javaclimb.entity.DailyStats;
import com.javaclimb.entity.FocusRecord;
import com.javaclimb.entity.FocusRecordAdd;
import com.javaclimb.entity.FocusStatistics;
import com.javaclimb.entity.UserInfo;
import com.javaclimb.exception.CustomException;
import com.javaclimb.mapper.FocusRecordAddMapper;
import com.javaclimb.mapper.FocusRecordMapper;
import com.javaclimb.mapper.UserInfoMapper;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class FocusRecordService {
        @Resource
        private FocusRecordMapper focusRecordMapper;
    @Resource
    private FocusRecordAddMapper focusRecordAddMapper;
    /**
     * 分页查询专注记录列表（按用户名/昵称模糊查询）
     */
    public PageInfo<FocusRecord> findPage(Integer pageNum, Integer pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<FocusRecord> list = focusRecordMapper.findByUserName(name);
        return PageInfo.of(list);
    }
    /**
     * 新增专注记录（前端已做参数校验，服务端仅做基础赋值）
     */
    public FocusRecordAdd add(FocusRecordAdd focusRecord) {
        /**
         * 新增专注记录（按分钟级计算时长，无需毫秒）
         */
            // 1. 自动填充创建时间（如果未传）
            if (focusRecord.getCreateTime() == null) {
                focusRecord.setCreateTime(new Date());
            }

            // 3. 插入数据
        focusRecordAddMapper.insert(focusRecord);
            return focusRecord;

    }

    /**
     * 修改专注记录
     */
    public void update(FocusRecordAdd focusRecord) {
        // 选择性更新（只更新非空字段）
        focusRecordAddMapper.updateByPrimaryKeySelective(focusRecord);
    }

    /**
     * 根据id删除专注记录
     */
    public void delete(Integer id) {
        focusRecordMapper.deleteByPrimaryKey(id);
    }

    //根据日期和openid查询
    public List<FocusRecord> findByOpenidAndDate(String openid, String date) {
        return focusRecordMapper.selectByOpenidAndDate(openid, date);
    }

    /**
     * 查询用户所有记录
     */
    public List<FocusRecord> findAllByOpenid(String openid) {
        return focusRecordMapper.selectAllByOpenid(openid);
    }

    /**
     * 获取统计数据
     */
    public FocusStatistics getStatistics(String openid) {
        FocusStatistics stats = new FocusStatistics();

        // 1. 总专注时长（category=1）
        Integer totalFocusDuration = focusRecordMapper.sumTotalDurationByOpenid(openid);
        stats.setTotalDuration(totalFocusDuration != null ? totalFocusDuration : 0);

        // 2. 有记录的天数
        Integer days = focusRecordMapper.countDistinctDaysByOpenid(openid);
        stats.setFocusDays(days != null ? days : 0);

        // 3. 日均专注时长
        if (days != null && days > 0 && totalFocusDuration != null) {
            stats.setAvgDuration(totalFocusDuration / days);
        } else {
            stats.setAvgDuration(0);
        }

        // 4. 获取每日统计数据（包含饼图和折线图需要的数据）
        List<DailyStats> dailyStats = focusRecordMapper.selectDailyFocusStats(openid);

        // 计算总记录条数
        int totalCount = 0;
        int focusTime = 0;
        int taskTime = 0;
        int reasonableRestTime = 0;
        int unreasonableRestTime = 0;

        if (dailyStats != null) {
            for (DailyStats ds : dailyStats) {
                focusTime += ds.getFocusDuration() != null ? ds.getFocusDuration() : 0;
                taskTime += ds.getTaskDuration() != null ? ds.getTaskDuration() : 0;
                reasonableRestTime += ds.getReasonableRestDuration() != null ? ds.getReasonableRestDuration() : 0;
                unreasonableRestTime += ds.getUnreasonableRestDuration() != null ? ds.getUnreasonableRestDuration() : 0;
            }
            totalCount = dailyStats.size();
        }

        stats.setTotalCount(totalCount);
        stats.setFocusTime(focusTime);
        stats.setTaskTime(taskTime);
        stats.setReasonableRestTime(reasonableRestTime);
        stats.setUnreasonableRestTime(unreasonableRestTime);

        // 5. 获取近7天数据用于折线图
        List<DailyStats> weeklyStats = getWeeklyStats(openid);
        stats.setWeeklyStats(weeklyStats);

        return stats;
    }

    /**
     * 获取近7天的每日统计数据
     */
    private List<DailyStats> getWeeklyStats(String openid) {
        List<DailyStats> allStats = focusRecordMapper.selectDailyFocusStats(openid);
        if (allStats == null || allStats.isEmpty()) {
            return null;
        }

        // 只返回最近7天的数据
        int count = Math.min(7, allStats.size());
        return allStats.subList(0, count);
    }
}

