package com.javaclimb.mapper;

import com.javaclimb.entity.SmallTarget;

import java.util.List;

public interface SmallTargetMapper {

    /**
     * 根据 openid 模糊查询
     */
    List<SmallTarget> findByOpenid(String openid);

    /**
     * 根据大目标 ID 查询
     */
    List<SmallTarget> findByBigTargetId(Integer bigTargetId);

    /**
     * 根据 id 查询
     */
    SmallTarget findById(Integer id);

    /**
     * 插入
     */
    void insert(SmallTarget smallTarget);

    /**
     * 更新
     */
    void update(SmallTarget smallTarget);

    /**
     * 删除
     */
    void delete(Integer id);

    /**
     * 级联删除：根据小目标ID删除关键结果
     */
    void deleteKeyResultsBySmallTargetId(Integer smallTargetId);
}
