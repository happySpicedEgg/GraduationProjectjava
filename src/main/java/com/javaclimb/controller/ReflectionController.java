package com.javaclimb.controller;

import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.Reflection;
import com.javaclimb.service.ReflectionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

// 复盘总体内容增删改查
@RestController
@RequestMapping("/reflection")
public class ReflectionController {

    @Resource
    private ReflectionService reflectionService;

    /**
     * 分页查询复盘内容列表
     *
     * @param pageNum  第几页
     * @param pageSize 每页大小
     * @param openid   按 openid 模糊查询
     */
    @GetMapping("/page/{openid}")
    public Result<PageInfo<Reflection>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @PathVariable String openid) {
        return Result.success(reflectionService.findPage(pageNum, pageSize, openid));
    }

    /**
     * 新增复盘内容
     */
    @PostMapping
    public Result<Reflection> add(@RequestBody Reflection reflection) {
        reflectionService.add(reflection);
        return Result.success(reflection);
    }

    /**
     * 更新复盘内容
     */
    @PutMapping
    public Result update(@RequestBody Reflection reflection) {
        reflectionService.update(reflection);
        return Result.success();
    }

    /**
     * 删除复盘内容
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        reflectionService.delete(id);
        return Result.success();
    }

    /**
     * 小程序端：根据 openid + 日期获取当天的复盘总体
     */
    @GetMapping("/one")
    public Result<Reflection> getOne(@RequestParam String openid,
                                     @RequestParam String date) {
        return Result.success(reflectionService.findByOpenidAndDate(openid, date));
    }
}

