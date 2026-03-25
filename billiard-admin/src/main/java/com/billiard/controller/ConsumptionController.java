package com.billiard.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.billiard.common.Result;
import com.billiard.entity.Consumption;
import com.billiard.entity.BilliardTable;
import com.billiard.entity.User;
import com.billiard.service.BilliardTableService;
import com.billiard.service.ConsumptionService;
import com.billiard.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/consumptions")
@CrossOrigin(origins = "*")
public class ConsumptionController {

    @Autowired
    private ConsumptionService consumptionService;
    @Autowired
    private UserService userService;
    @Autowired
    private BilliardTableService tableService;

    @GetMapping
    public Result list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String type) {
        Page<Consumption> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Consumption> wrapper = new QueryWrapper<>();
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq("type", type);
        }
        wrapper.orderByDesc("create_time");
        Page<Consumption> result = consumptionService.page(page, wrapper);
        
        // 填充关联信息
        List<Consumption> records = result.getRecords();
        if (!records.isEmpty()) {
            List<Long> userIds = records.stream().map(Consumption::getUserId).collect(Collectors.toList());
            List<Long> tableIds = records.stream().map(Consumption::getTableId).collect(Collectors.toList());
            Map<Long, String> userMap = userService.listByIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : u.getUsername()));
            Map<Long, String> tableMap = tableService.listByIds(tableIds).stream()
                    .collect(Collectors.toMap(BilliardTable::getId, BilliardTable::getTableNo));
            records.forEach(c -> {
                c.setUserName(userMap.get(c.getUserId()));
                c.setTableNo(tableMap.get(c.getTableId()));
            });
        }
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Consumption consumption = consumptionService.getById(id);
        return Result.success(consumption);
    }

    @PostMapping
    public Result add(@RequestBody Consumption consumption) {
        consumptionService.save(consumption);
        return Result.success("添加成功");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        consumptionService.removeById(id);
        return Result.success("删除成功");
    }
}
