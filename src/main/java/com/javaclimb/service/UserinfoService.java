package com.javaclimb.service;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.javaclimb.common.ResultCode;
import com.javaclimb.entity.UserInfo;
import com.javaclimb.exception.CustomException;
import com.javaclimb.mapper.UserInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class UserinfoService {
        @Resource
        private UserInfoMapper userInfoMapper;

    //登录功能
    public UserInfo login(String name, String password) {
        List<UserInfo> list = userInfoMapper.findByNameToLogin(name);
        if (CollectionUtil.isEmpty(list)) {
            throw new CustomException(ResultCode.USER_NOT_EXIST_ERROR);
        }
        //判断密码是否正确
        if (!Objects.equals(password, list.get(0).getPassword())) {
            throw new CustomException(ResultCode.USER_ACCOUNT_ERROR);
        }
        return list.get(0);

    }
    /**
     * 重置密码（忘记密码）
     */
    public UserInfo resetPassword(String name){
        //判断数据库里是否有该用户
        List<UserInfo> list = userInfoMapper.findByName(name);
        if(CollectionUtil.isEmpty(list)){
            throw new CustomException(ResultCode.USER_NOT_EXIST_ERROR);
        }
        list.get(0).setPassword("123456");
        userInfoMapper.updateByPrimaryKeySelective(list.get(0));
        return list.get(0);
    }

    /**
     * 分页查询用户列表
     */
    public PageInfo<UserInfo> findPage(Integer pageNum, Integer pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<UserInfo> list = userInfoMapper.findByName(name);
        return PageInfo.of(list);
    }

    /**
     * 新增用户
     */
    public UserInfo add(UserInfo userInfo){
        List<UserInfo> list = userInfoMapper.findByName(userInfo.getName());
        // 判断用户是否已存在
        if(!CollectionUtil.isEmpty(list)){
            return list.get(0);
        }

        if(StrUtil.isBlank(userInfo.getPassword())){
            // 默认密码123456
            userInfo.setPassword("123456");
        } else {
            userInfo.setPassword(userInfo.getPassword());
        }

        // 设置默认新增用户是用户
        userInfo.setPrivilegeLevel(2);
        userInfo.setCreateTime(new Date());
        userInfoMapper.insert(userInfo);
        return userInfo;
    }
    /**
     * 修改用户
     */
    public void update(UserInfo userInfo){
        userInfoMapper.updateByPrimaryKeySelective(userInfo);
    }

    /**
     * 根据id删除用户
     */
    public void delete(Long id){
        userInfoMapper.deleteByPrimaryKey(id);
    }

    // 根据微信openid查找
    public UserInfo findByOpenid(String openid) {
        return userInfoMapper.findByOpenid(openid);
    }
}

