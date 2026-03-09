package com.javaclimb.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.entity.BigTarget;
import com.javaclimb.entity.SmallTarget;
import com.javaclimb.mapper.BigTargetMapper;
import com.javaclimb.service.SmallTargetService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BigTargetService {

    @Resource
    private BigTargetMapper bigTargetMapper;

    @Resource
    private SmallTargetService smallTargetService;

    /**
     * 分页查询
     */
    public PageInfo<BigTarget> findPage(Integer pageNum, Integer pageSize, String openid) {
        PageHelper.startPage(pageNum, pageSize);
        List<BigTarget> list = bigTargetMapper.findByOpenid(openid);
        return new PageInfo<>(list);
    }

    /**
     * 新增
     */
    public void add(BigTarget bigTarget) {
        bigTargetMapper.insert(bigTarget);
    }

    /**
     * 更新
     */
    public void update(BigTarget bigTarget) {
        bigTargetMapper.update(bigTarget);
    }

    /**
     * 删除（级联删除）
     */
    public void delete(Integer id) {
        // 先查询该大目标下的所有小目标
        List<SmallTarget> smallTargets = smallTargetService.findByBigTargetId(id);
        // 对每个小目标调用delete方法，会级联删除关键结果
        for (SmallTarget smallTarget : smallTargets) {
            smallTargetService.delete(smallTarget.getId());
        }
        // 再删除大目标
        bigTargetMapper.delete(id);
    }

    /**
     * 根据openid查询
     */
    public List<BigTarget> findByOpenid(String openid) {
        return bigTargetMapper.findByOpenid(openid);
    }

    /**
     * 根据id查询
     */
    public BigTarget findById(Integer id) {
        return bigTargetMapper.findById(id);
    }

    /**
     * 更新复盘内容
     */
    public void updateReview(Integer id, String review) {
        bigTargetMapper.updateReview(id, review);
    }
}
