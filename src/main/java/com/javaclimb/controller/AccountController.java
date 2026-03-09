package com.javaclimb.controller;

import cn.hutool.core.util.StrUtil;
import com.javaclimb.common.Common;
import com.javaclimb.common.Result;
import com.javaclimb.common.ResultCode;
import com.javaclimb.exception.CustomException;
import com.javaclimb.service.UserinfoService;
import org.springframework.web.bind.annotation.*;
import com.javaclimb.entity.UserInfo;
import org.springframework.web.bind.annotation.PostMapping;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Date;


//登录退出相关控制器
@RestController
public class AccountController {
    @Resource
    private UserinfoService userInfoService;
    //登录
    @PostMapping("/login")
    public Result<UserInfo> login(@RequestBody UserInfo userInfo, HttpServletRequest request){
        if(StrUtil.isBlank(userInfo.getName())|| StrUtil.isBlank(userInfo.getPassword())){
            throw new CustomException(ResultCode.USER_ACCOUNT_ERROR);
        }
        //todo 从数据库查询账号密码是否正确，放到session
        UserInfo login = userInfoService.login(userInfo.getName(),userInfo.getPassword());
        HttpSession session = request.getSession();
        session.setAttribute(Common.USER_INFO,login);
        session.setMaxInactiveInterval(60*60*24);
        return Result.success(login);
    }

    /**
     * 重置密码为123456
     */
    @PostMapping("/resetPassword")
    public Result<UserInfo> resetPassword(@RequestBody UserInfo userInfo){
        return Result.success(userInfoService.resetPassword(userInfo.getName()));
    }
    /**
     * 登出
     */
    @GetMapping("/logout")
    public Result logout(HttpServletRequest request){
        request.getSession().setAttribute(Common.USER_INFO, null);
        return Result.success();
    }

    /**
     * 小程序端用户注册
     */
    @PostMapping("/register")
    public Result<UserInfo> register(@RequestBody UserInfo userInfo, HttpServletRequest request){
        if(StrUtil.isBlank(userInfo.getName()) || StrUtil.isBlank(userInfo.getPassword())){
            throw new CustomException(ResultCode.PARAM_ERROR);
        }
        UserInfo register = userInfoService.add(userInfo);
        HttpSession session = request.getSession();
        session.setAttribute(Common.USER_INFO,register);
        session.setMaxInactiveInterval(60*60*24);
        return Result.success(register);
    }

    /**
     * 判断用户是否已登录
     */
    @GetMapping("/auth")
    public Result getAuth(HttpServletRequest request){
        Object user = request.getSession().getAttribute(Common.USER_INFO);
        if(user == null){
            return Result.error("401", "未登录");
        }
        return Result.success(user);
    }


    @PostMapping("/mini/login")
    public Result<UserInfo> miniLogin(@RequestParam String code,
                                      @RequestParam String nickName,
                                      @RequestParam String avatarUrl) {
        // 模拟：直接用 code 作为 openid 使用（真实环境应调用微信接口换取 openid）
        String fakeOpenid = "wx_" + code;  // 加前缀避免冲突


        // 根据 openid 查询用户
        UserInfo user = userInfoService.findByOpenid(fakeOpenid);
        if (user == null) {
            // 自动注册：创建新用户
            user = new UserInfo();

            user.setOpenid(fakeOpenid);
            user.setName("user_" + fakeOpenid.substring(0, 6));  // 生成默认用户名
            user.setNickname(nickName);      // 微信昵称
            user.setAvatar(avatarUrl);       // 微信头像（可直接用链接）
            user.setPassword("123456");       // 默认密码
            user.setPrivilegeLevel(2);
            user.setCreateTime(new Date());
            userInfoService.add(user);
        } else {
            // 用户已存在，更新昵称和头像（可选，保持最新）
            user.setNickname(nickName);
            user.setAvatar(avatarUrl);
            userInfoService.update(user);
        }

        return Result.success(user);
    }
}
