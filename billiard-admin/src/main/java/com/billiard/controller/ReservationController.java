//package com.billiard.controller;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.billiard.common.Result;
//import com.billiard.entity.Reservation;
//import com.billiard.entity.BilliardTable;
//import com.billiard.entity.User; // 建议导入 User 类，避免写全限定名
//import com.billiard.service.BilliardTableService;
//import com.billiard.service.ReservationService;
//import com.billiard.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.Duration;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/api/reservations")
//@CrossOrigin(origins = "*")
//public class ReservationController {
//
//    @Autowired
//    private ReservationService reservationService;
//    @Autowired
//    private UserService userService;
//    @Autowired
//    private BilliardTableService tableService;
//
//    @GetMapping
//    public Result list(
//            @RequestParam(defaultValue = "1") Integer pageNum,
//            @RequestParam(defaultValue = "10") Integer pageSize,
//            @RequestParam(required = false) Long userId,
//            @RequestParam(required = false) Long tableId,
//            @RequestParam(required = false) Integer status) {
//
//        Page<Reservation> page = new Page<>(pageNum, pageSize);
//        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
//
//        if (userId != null) {
//            wrapper.eq("user_id", userId);
//        }
//        if (tableId != null) {
//            wrapper.eq("table_id", tableId);
//        }
//        if (status != null) {
//            wrapper.eq("status", status);
//        }
//        wrapper.orderByDesc("create_time");
//
//        // 执行分页查询
//        Page<Reservation> result = reservationService.page(page, wrapper);
//
//        // 填充关联信息
//        List<Reservation> records = result.getRecords();
//
//        // 【关键修改】只有当记录不为空时，才去查用户和桌子信息
//        if (!records.isEmpty()) {
//            List<Long> userIds = records.stream()
//                    .map(Reservation::getUserId)
//                    .collect(Collectors.toList());
//
//            List<Long> tableIds = records.stream()
//                    .map(Reservation::getTableId)
//                    .collect(Collectors.toList());
//
//            // 1. 构建用户映射 (修复了 Lambda 表达式逻辑)
//            Map<Long, String> userMap = userService.listByIds(userIds).stream()
//                    .collect(Collectors.toMap(
//                            User::getId, // 假设已导入 User 类，否则用 com.billiard.entity.User::getId
//                            user -> {
//                                String nickname = user.getNickname();
//                                if (nickname != null && !nickname.trim().isEmpty()) {
//                                    return nickname;
//                                }
//                                String username = user.getUsername();
//                                return username != null ? username : "未命名";
//                            }
//                    ));
//
//            // 2. 构建球桌映射
//            Map<Long, String> tableMap = tableService.listByIds(tableIds).stream()
//                    .collect(Collectors.toMap(BilliardTable::getId, BilliardTable::getTableNo));
//
//            // 3. 将映射回填到记录中
//            records.forEach(r -> {
//                r.setUserName(userMap.get(r.getUserId()));
//                r.setTableNo(tableMap.get(r.getTableId()));
//            });
//        }
//
//        // 【关键修改】无论 records 是否为空，最后都统一在这里返回
//        return Result.success(result);
//    }
//
//    @GetMapping("/all")
//    public Result listAll(
//            @RequestParam(required = false) Long userId,
//            @RequestParam(required = false) Integer status) {
//        QueryWrapper<Reservation> wrapper = new QueryWrapper<>();
//        if (userId != null) {
//            wrapper.eq("user_id", userId);
//        }
//        if (status != null) {
//            wrapper.eq("status", status);
//        }
//        wrapper.orderByDesc("create_time");
//        List<Reservation> list = reservationService.list(wrapper);
//        return Result.success(list);
//    }
//
//    @GetMapping("/{id}")
//    public Result getById(@PathVariable Long id) {
//        Reservation reservation = reservationService.getById(id);
//        return Result.success(reservation);
//    }
//
//    @PostMapping
//    public Result add(@RequestBody Reservation reservation) {
//        if (reservation.getStartTime() != null && reservation.getEndTime() != null) {
//            BilliardTable table = tableService.getById(reservation.getTableId());
//            if (table != null) {
//                Duration duration = Duration.between(reservation.getStartTime(), reservation.getEndTime());
//                long hours = duration.toHours();
//                if (duration.toMinutesPart() > 0) {
//                    hours += 1;
//                }
//                reservation.setTotalFee(table.getHourlyRate().multiply(java.math.BigDecimal.valueOf(hours)));
//            }
//        }
//        reservationService.save(reservation);
//        return Result.success("预约成功");
//    }
//
//    @PutMapping
//    public Result update(@RequestBody Reservation reservation) {
//        if (reservation.getStartTime() != null && reservation.getEndTime() != null) {
//            BilliardTable table = tableService.getById(reservation.getTableId());
//            if (table != null) {
//                Duration duration = Duration.between(reservation.getStartTime(), reservation.getEndTime());
//                long hours = duration.toHours();
//                if (duration.toMinutesPart() > 0) {
//                    hours += 1;
//                }
//                reservation.setTotalFee(table.getHourlyRate().multiply(java.math.BigDecimal.valueOf(hours)));
//            }
//        }
//        reservationService.updateById(reservation);
//        return Result.success("更新成功");
//    }
//
//    @DeleteMapping("/{id}")
//    public Result delete(@PathVariable Long id) {
//        reservationService.removeById(id);
//        return Result.success("删除成功");
//    }
//}



package com.billiard.controller;

import com.billiard.common.Result;
import com.billiard.entity.Reservation;
import com.billiard.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 预约控制器 - 包含权限控制
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 创建预约
     * 普通用户只能给自己预约
     */
    @PostMapping
    public Result create(@RequestBody Reservation reservation, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        // 普通用户只能给自己预约
        if ("user".equals(role) && !reservation.getUserId().equals(userId)) {
            return Result.error("只能给自己预约");
        }

        reservationService.save(reservation);
        return Result.success("预约成功");
    }

    /**
     * 获取预约列表
     * 普通用户只能看自己的预约
     */
    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if ("user".equals(role)) {
            // 普通用户只能看自己的预约
            List<Reservation> list = reservationService.lambdaQuery()
                    .eq(Reservation::getUserId, userId)
                    .list();
            return Result.success(list);
        }
        // 管理员和老板看全部
        return Result.success(reservationService.list());
    }

    /**
     * 根据ID获取预约详情
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }

        // 普通用户只能查看自己的预约
        if ("user".equals(role) && !reservation.getUserId().equals(userId)) {
            return Result.error("无权查看他人预约");
        }

        return Result.success(reservation);
    }

    /**
     * 更新预约
     * 普通用户只能修改自己的预约
     */
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody Reservation reservation, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        Reservation existingReservation = reservationService.getById(id);
        if (existingReservation == null) {
            return Result.error("预约不存在");
        }

        // 普通用户只能修改自己的预约
        if ("user".equals(role) && !existingReservation.getUserId().equals(userId)) {
            return Result.error("无权修改他人预约");
        }

        reservation.setId(id);
        reservationService.updateById(reservation);
        return Result.success("更新成功");
    }

    /**
     * 删除预约
     * 普通用户只能删除自己的预约
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        Reservation reservation = reservationService.getById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }

        // 普通用户只能删除自己的预约
        if ("user".equals(role) && !reservation.getUserId().equals(userId)) {
            return Result.error("无权删除他人预约");
        }

        reservationService.removeById(id);
        return Result.success("删除成功");
    }
}
