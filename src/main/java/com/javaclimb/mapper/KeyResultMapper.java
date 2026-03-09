package com.javaclimb.mapper;

import com.javaclimb.entity.KeyResult;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

@Repository
public interface KeyResultMapper extends Mapper<KeyResult> {

    /**
     * 根据 openid 精确查询该用户的所有关键结果
     */
    List<KeyResult> findByOpenid(@Param("openid") String openid);

    /**
     * 根据小目标 ID 查询其下的所有关键结果
     */
    List<KeyResult> findBySmallTargetId(@Param("smallTargetId") Integer smallTargetId);
}