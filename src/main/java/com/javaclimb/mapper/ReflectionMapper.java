package com.javaclimb.mapper;

import com.javaclimb.entity.Reflection;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

@Repository
public interface ReflectionMapper extends Mapper<Reflection> {

    /**
     * 根据 openid 和日期查询当天的复盘总体
     */
    Reflection selectByOpenidAndDate(@Param("openid") String openid,
                                     @Param("recordDate") String recordDate);
}