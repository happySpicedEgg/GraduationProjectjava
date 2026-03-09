package com.javaclimb.controller;

import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.SmallTarget;
import com.javaclimb.service.SmallTargetService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

// 小目标增删改查
@RestController
@RequestMapping("/smallTarget")
public class SmallTargetController {

    @Resource
    private SmallTargetService smallTargetService;

    /**
     * 分页查询小目标列表
     *
     * @param pageNum  第几页
     * @param pageSize 每页大小
     * @param openid   按 openid 模糊查询
     */
    @GetMapping("/page/{openid}")
    public Result<PageInfo<SmallTarget>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @PathVariable String openid) {
        return Result.success(smallTargetService.findPage(pageNum, pageSize, openid));
    }

    /**
     * 新增小目标
     */
    @PostMapping
    public Result<SmallTarget> add(@RequestBody SmallTarget smallTarget) {
        smallTargetService.add(smallTarget);
        return Result.success(smallTarget);
    }

    /**
     * 更新小目标
     */
    @PutMapping
    public Result update(@RequestBody SmallTarget smallTarget) {
        smallTargetService.update(smallTarget);
        return Result.success();
    }

    /**
     * 删除小目标
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        smallTargetService.delete(id);
        return Result.success();
    }

    /**
     * 小程序端：根据 openid 获取该用户所有小目标
     */
    @GetMapping("/list")
    public Result<List<SmallTarget>> list(@RequestParam String openid) {
        return Result.success(smallTargetService.findByOpenid(openid));
    }

    /**
     * 小程序端：根据大目标 ID 获取其下所有小目标
     */
    @GetMapping("/list/{bigTargetId}")
    public Result<List<SmallTarget>> listByBigTargetId(@PathVariable Integer bigTargetId) {
        return Result.success(smallTargetService.findByBigTargetId(bigTargetId));
    }

    /**
     * 小程序端：根据 id 获取单个小目标详情
     */
    @GetMapping("/{id}")
    public Result<SmallTarget> getById(@PathVariable Integer id) {
        return Result.success(smallTargetService.findById(id));
    }
}
