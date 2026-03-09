package com.javaclimb.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.entity.KeyResult;
import com.javaclimb.mapper.KeyResultMapper;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class KeyResultService {

    @Resource
    private KeyResultMapper keyResultMapper;

    /**
     * 分页查询关键结果列表（按 openid 模糊查询）
     */
    public PageInfo<KeyResult> findPage(Integer pageNum, Integer pageSize, String openid) {
        PageHelper.startPage(pageNum, pageSize);
        Example example = new Example(KeyResult.class);
        example.setOrderByClause("create_time desc");
        Example.Criteria criteria = example.createCriteria();
        if (StrUtil.isNotBlank(openid) && !"all".equals(openid)) {
            criteria.andLike("openid", "%" + openid + "%");
        }
        List<KeyResult> list = keyResultMapper.selectByExample(example);
        return PageInfo.of(list);
    }

    /**
     * 新增关键结果
     */
    public KeyResult add(KeyResult keyResult) {
        if (keyResult.getCreateTime() == null) {
            keyResult.setCreateTime(new Date());
        }
        if (keyResult.getStatus() == null) {
            keyResult.setStatus(1); // 默认进行中
        }
        if (keyResult.getScoreMax() == null) {
            keyResult.setScoreMax(10); // 默认最大分数为10
        }
        if (keyResult.getScore() == null) {
            keyResult.setScore(0); // 默认当前分数为0
        }
        keyResultMapper.insertSelective(keyResult);
        return keyResult;
    }

    /**
     * 修改关键结果
     */
    public void update(KeyResult keyResult) {
        keyResultMapper.updateByPrimaryKeySelective(keyResult);
    }

    /**
     * 根据 id 删除关键结果
     */
    public void delete(Integer id) {
        keyResultMapper.deleteByPrimaryKey(id);
    }

    /**
     * 根据 id 查询
     */
    public KeyResult findById(Integer id) {
        return keyResultMapper.selectByPrimaryKey(id);
    }

    /**
     * 根据 openid 查询所有关键结果（用于小程序）
     */
    public List<KeyResult> findByOpenid(String openid) {
        return keyResultMapper.findByOpenid(openid);
    }

    /**
     * 根据小目标 ID 查询其下所有关键结果（用于小程序）
     */
    public List<KeyResult> findBySmallTargetId(Integer smallTargetId) {
        return keyResultMapper.findBySmallTargetId(smallTargetId);
    }
}
