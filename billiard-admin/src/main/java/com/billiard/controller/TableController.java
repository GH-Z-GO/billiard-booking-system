package com.billiard.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.BilliardTable;
import com.billiard.service.BilliardTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@CrossOrigin(origins = "*")
public class TableController {

    @Autowired
    private BilliardTableService tableService;

    @GetMapping
    public Result list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        Page<BilliardTable> page = new Page<>(pageNum, pageSize);
        QueryWrapper<BilliardTable> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("table_no", keyword);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        Page<BilliardTable> result = tableService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result listAll(@RequestParam(required = false) Integer status) {
        QueryWrapper<BilliardTable> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("table_no");
        List<BilliardTable> list = tableService.list(wrapper);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        BilliardTable table = tableService.getById(id);
        return Result.success(table);
    }

    @PostMapping
    public Result add(@RequestBody BilliardTable table) {
        tableService.save(table);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result update(@RequestBody BilliardTable table) {
        tableService.updateById(table);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        tableService.removeById(id);
        return Result.success("删除成功");
    }
}
