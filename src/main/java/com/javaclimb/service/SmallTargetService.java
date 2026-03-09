package com.javaclimb.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.entity.SmallTarget;
import com.javaclimb.mapper.SmallTargetMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class SmallTargetService {

    @Resource
    private SmallTargetMapper smallTargetMapper;

    /**
     * 分页查询
     */
    public PageInfo<SmallTarget> findPage(Integer pageNum, Integer pageSize, String openid) {
        PageHelper.startPage(pageNum, pageSize);
        List<SmallTarget> list = smallTargetMapper.findByOpenid(openid);
        return new PageInfo<>(list);
    }

    /**
     * 新增
     */
    public void add(SmallTarget smallTarget) {
        smallTargetMapper.insert(smallTarget);
    }

    /**
     * 更新
     */
    public void update(SmallTarget smallTarget) {
        smallTargetMapper.update(smallTarget);
    }

    /**
     * 删除
     */
    public void delete(Integer id) {
        // 先删除关联的关键结果
        smallTargetMapper.deleteKeyResultsBySmallTargetId(id);
        // 再删除小目标
        smallTargetMapper.delete(id);
    }

    /**
     * 根据openid查询
     */
    public List<SmallTarget> findByOpenid(String openid) {
        return smallTargetMapper.findByOpenid(openid);
    }

    /**
     * 根据大目标ID查询
     */
    public List<SmallTarget> findByBigTargetId(Integer bigTargetId) {
        return smallTargetMapper.findByBigTargetId(bigTargetId);
    }

    /**
     * 根据id查询
     */
    public SmallTarget findById(Integer id) {
        return smallTargetMapper.findById(id);
    }
}
