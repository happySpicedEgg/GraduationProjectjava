package com.javaclimb.controller;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.UserInfo;
import com.javaclimb.service.UserinfoService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

//用户增删改查
@RestController
@RequestMapping(value = "/userInfo")
public class UserInfoController {
    @Resource
    private UserinfoService userInfoService;

    /**
     * 分页查询用户列表
     * @param pageNum 第几页
     * @param pageSize 每页大小
     * @param name 用户名
     */
    @GetMapping("/page/{name}")
    public Result<PageInfo<UserInfo>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @PathVariable String name) {
        return Result.success(userInfoService.findPage(pageNum, pageSize, name));
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<UserInfo> add(@RequestBody UserInfo userInfo){
        userInfoService.add(userInfo);
        return Result.success(userInfo);
    }

    //更新用户

    @PutMapping
    public Result update(@RequestBody UserInfo userInfo) {
        // 如果传入了 openid，说明是小程序端调用，需要根据 openid 找到对应用户
        if (StrUtil.isNotBlank(userInfo.getOpenid())) {
            UserInfo existing = userInfoService.findByOpenid(userInfo.getOpenid());
            if (existing == null) {
                return Result.error("400","用户不存在");
            }
            // 只更新允许的字段（昵称、头像）
            existing.setNickname(userInfo.getNickname());
            existing.setAvatar(userInfo.getAvatar());
            // 如果传了密码，也允许更新（可选）
            if (StrUtil.isNotBlank(userInfo.getPassword())) {
                existing.setPassword(userInfo.getPassword());
            }
            userInfoService.update(existing);
        } else {
            // 没有 openid，说明是后台管理调用，直接按 id 更新（保持原有逻辑）
            userInfoService.update(userInfo);
        }
        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id){
        userInfoService.delete(id);
        return Result.success();
    }


}
