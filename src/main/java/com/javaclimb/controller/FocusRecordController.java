package com.javaclimb.controller;

import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.FocusRecord;
import com.javaclimb.entity.FocusRecordAdd;
import com.javaclimb.entity.FocusStatistics;
import com.javaclimb.service.FocusRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

//用户增删改查
@RestController
@RequestMapping(value = "/focusRecord")
public class FocusRecordController {
    @Resource
    private FocusRecordService focusrecordservice;

    /**
     * 分页查询用户列表
     * @param pageNum 第几页
     * @param pageSize 每页大小
     * @param name 用户名
     */
    @GetMapping("/page/{name}")
    public Result<PageInfo<FocusRecord>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                           @RequestParam(defaultValue = "10") Integer pageSize,
                                           @PathVariable String name) {
        return Result.success(focusrecordservice.findPage(pageNum, pageSize, name));
    }

    /**
     * 新增用户
     */
    @PostMapping
    public Result<FocusRecordAdd> add(@RequestBody FocusRecordAdd FocusRecord){
        focusrecordservice.add(FocusRecord);
        return Result.success(FocusRecord);
    }

    //更新用户
    @PutMapping
    public Result<FocusRecordAdd> update(@RequestBody FocusRecordAdd FocusRecord){
        focusrecordservice.update(FocusRecord);
        return Result.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable int id){
        focusrecordservice.delete(id);
        return Result.success();
    }

    //根据日期和openid查询
    @GetMapping("/list")
    public Result<List<FocusRecord>> list(@RequestParam String openid, @RequestParam String date) {
        List<FocusRecord> list = focusrecordservice.findByOpenidAndDate(openid, date);
        return Result.success(list);
    }

    //查询用户所有记录（累计统计用）
    @GetMapping("/listAll")
    public Result<List<FocusRecord>> listAll(@RequestParam String openid) {
        List<FocusRecord> list = focusrecordservice.findAllByOpenid(openid);
        return Result.success(list);
    }

    //获取统计数据（累计统计：总时长、日均时长、饼图数据、7天折线图数据）
    @GetMapping("/statistics")
    public Result<FocusStatistics> statistics(@RequestParam String openid) {
        FocusStatistics stats = focusrecordservice.getStatistics(openid);
        return Result.success(stats);
    }

}
