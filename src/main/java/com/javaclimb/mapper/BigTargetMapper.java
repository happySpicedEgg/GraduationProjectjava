package com.javaclimb.mapper;

import com.javaclimb.entity.BigTarget;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BigTargetMapper {

    /**
     * 根据 openid 查询
     */
    List<BigTarget> findByOpenid(String openid);

    /**
     * 根据 id 查询
     */
    BigTarget findById(Integer id);

    /**
     * 插入
     */
    void insert(BigTarget bigTarget);

    /**
     * 更新
     */
    void update(BigTarget bigTarget);

    /**
     * 删除
     */
    void delete(Integer id);

    /**
     * 级联删除：根据大目标ID删除小目标
     */
    void deleteSmallTargetsByBigTargetId(Integer bigTargetId);

    /**
     * 更新复盘内容
     */
    void updateReview(@Param("id") Integer id, @Param("review") String review);
}
