package com.billiard.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.Coach;
import com.billiard.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coaches")
@CrossOrigin(origins = "*")
public class CoachController {

    @Autowired
    private CoachService coachService;

    @GetMapping
    public Result list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Coach> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Coach> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("name", keyword).or().like("specialty", keyword));
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<Coach> result = coachService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result listAll(@RequestParam(required = false) Integer status) {
        QueryWrapper<Coach> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("name");
        List<Coach> list = coachService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Coach coach = coachService.getById(id);
        return Result.success(coach);
    }

    @PostMapping
    public Result add(@RequestBody Coach coach) {
        coachService.save(coach);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result update(@RequestBody Coach coach) {
        coachService.updateById(coach);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        coachService.removeById(id);
        return Result.success("删除成功");
    }
}
