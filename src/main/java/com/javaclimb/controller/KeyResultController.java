package com.javaclimb.controller;

import com.github.pagehelper.PageInfo;
import com.javaclimb.common.Result;
import com.javaclimb.entity.KeyResult;
import com.javaclimb.service.KeyResultService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

// 关键结果增删改查
@RestController
@RequestMapping("/keyResult")
public class KeyResultController {

    @Resource
    private KeyResultService keyResultService;

    /**
     * 分页查询关键结果列表
     *
     * @param pageNum  第几页
     * @param pageSize 每页大小
     * @param openid   按 openid 模糊查询
     */
    @GetMapping("/page/{openid}")
    public Result<PageInfo<KeyResult>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize,
                                             @PathVariable String openid) {
        return Result.success(keyResultService.findPage(pageNum, pageSize, openid));
    }

    /**
     * 新增关键结果
     */
    @PostMapping
    public Result<KeyResult> add(@RequestBody KeyResult keyResult) {
        keyResultService.add(keyResult);
        return Result.success(keyResult);
    }

    /**
     * 更新关键结果
     */
    @PutMapping
    public Result update(@RequestBody KeyResult keyResult) {
        keyResultService.update(keyResult);
        return Result.success();
    }

    /**
     * 删除关键结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        keyResultService.delete(id);
        return Result.success();
    }

    /**
     * 小程序端：根据 openid 获取该用户所有关键结果
     */
    @GetMapping("/list")
    public Result<List<KeyResult>> list(@RequestParam String openid) {
        return Result.success(keyResultService.findByOpenid(openid));
    }

    /**
     * 小程序端：根据小目标 ID 获取其下所有关键结果
     */
    @GetMapping("/list/{smallTargetId}")
    public Result<List<KeyResult>> listBySmallTargetId(@PathVariable Integer smallTargetId) {
        return Result.success(keyResultService.findBySmallTargetId(smallTargetId));
    }

    /**
     * 小程序端：根据 id 获取单个关键结果详情
     */
    @GetMapping("/{id}")
    public Result<KeyResult> getById(@PathVariable Integer id) {
        return Result.success(keyResultService.findById(id));
    }

    /**
     * 更新关键结果的分数值（当前值和最大值）
     * 用于 AI 意图识别后更新关键结果进度
     */
    @PutMapping("/updateScore")
    public Result<KeyResult> updateScore(@RequestBody KeyResult keyResult) {
        KeyResult existing = keyResultService.findById(keyResult.getId());
        if (existing == null) {
            return Result.error("404", "关键结果不存在");
        }
        if (keyResult.getScore() != null) {
            existing.setScore(keyResult.getScore());
        }
        if (keyResult.getScoreMax() != null) {
            existing.setScoreMax(keyResult.getScoreMax());
        }
        keyResultService.update(existing);
        return Result.success(existing);
    }
}
