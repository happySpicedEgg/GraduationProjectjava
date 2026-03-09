package com.javaclimb.mapper;

import com.javaclimb.entity.DailyStats;
import com.javaclimb.entity.FocusRecord;
import com.javaclimb.entity.UserInfo;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

@Repository
public interface FocusRecordMapper extends Mapper<FocusRecord> {
    List<FocusRecord> findByUserName(@Param("name") String name);
    List<FocusRecord> selectByOpenidAndDate(@Param("openid") String openid, @Param("recordDate") String recordDate);

    // 查询用户所有记录
    List<FocusRecord> selectAllByOpenid(@Param("openid") String openid);

    // 统计总时长
    Integer sumTotalDurationByOpenid(@Param("openid") String openid);

    // 统计有记录的天数
    Integer countDistinctDaysByOpenid(@Param("openid") String openid);

    // 按日期统计每天专注时长
    List<DailyStats> selectDailyFocusStats(@Param("openid") String openid);
}