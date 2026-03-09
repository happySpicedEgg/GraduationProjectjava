package com.javaclimb.controller;

import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.BigTarget;
import com.javaclimb.service.BigTargetService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

// 大目标增删改查
@RestController
@RequestMapping("/bigTarget")
public class BigTargetController {

    @Resource
    private BigTargetService bigTargetService;

    /**
     * 分页查询大目标列表
     */
    @GetMapping("/page/{openid}")
    public Result<PageInfo<BigTarget>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize,
                                            @PathVariable String openid) {
        return Result.success(bigTargetService.findPage(pageNum, pageSize, openid));
    }

    /**
     * 新增大目标
     */
    @PostMapping
    public Result<BigTarget> add(@RequestBody BigTarget bigTarget) {
        bigTargetService.add(bigTarget);
        return Result.success(bigTarget);
    }

    /**
     * 更新大目标
     */
    @PutMapping
    public Result update(@RequestBody BigTarget bigTarget) {
        bigTargetService.update(bigTarget);
        return Result.success();
    }

    /**
     * 删除大目标（级联删除）
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        bigTargetService.delete(id);
        return Result.success();
    }

    /**
     * 小程序端：根据 openid 获取该用户所有大目标
     */
    @GetMapping("/list")
    public Result<List<BigTarget>> list(@RequestParam String openid) {
        return Result.success(bigTargetService.findByOpenid(openid));
    }

    /**
     * 小程序端：根据 id 获取单个大目标详情
     */
    @GetMapping("/{id}")
    public Result<BigTarget> getById(@PathVariable Integer id) {
        return Result.success(bigTargetService.findById(id));
    }

    /**
     * 更新大目标复盘内容
     */
    @PutMapping("/review")
    public Result updateReview(@RequestBody BigTarget bigTarget) {
        bigTargetService.updateReview(bigTarget.getId(), bigTarget.getReview());
        return Result.success();
    }
}
