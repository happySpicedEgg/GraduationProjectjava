package com.javaclimb.service;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.entity.Reflection;
import com.javaclimb.mapper.ReflectionMapper;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class ReflectionService {

    @Resource
    private ReflectionMapper reflectionMapper;

    /**
     * 分页查询复盘内容列表（按 openid 模糊查询）
     */
    public PageInfo<Reflection> findPage(Integer pageNum, Integer pageSize, String openid) {
        PageHelper.startPage(pageNum, pageSize);
        Example example = new Example(Reflection.class);
        example.setOrderByClause("create_time desc");
        Example.Criteria criteria = example.createCriteria();
        if (StrUtil.isNotBlank(openid) && !"all".equals(openid)) {
            criteria.andLike("openid", "%" + openid + "%");
        }
        List<Reflection> list = reflectionMapper.selectByExample(example);
        return PageInfo.of(list);
    }

    /**
     * 新增复盘内容
     */
    public Reflection add(Reflection reflection) {
        if (reflection.getCreateTime() == null) {
            reflection.setCreateTime(new Date());
        }
        reflectionMapper.insertSelective(reflection);
        return reflection;
    }

    /**
     * 根据 openid 和日期查询当天的复盘总体
     */
    public Reflection findByOpenidAndDate(String openid, String recordDate) {
        return reflectionMapper.selectByOpenidAndDate(openid, recordDate);
    }

    /**
     * 修改复盘内容
     */
    public void update(Reflection reflection) {
        reflectionMapper.updateByPrimaryKeySelective(reflection);
    }

    /**
     * 根据 id 删除复盘内容
     */
    public void delete(Integer id) {
        reflectionMapper.deleteByPrimaryKey(id);
    }
}

