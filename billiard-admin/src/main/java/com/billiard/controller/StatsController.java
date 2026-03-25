package com.billiard.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.billiard.common.Result;
import com.billiard.entity.*;
import com.billiard.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = "*")
public class StatsController {

    @Autowired
    private UserService userService;
    @Autowired
    private BilliardTableService tableService;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ConsumptionService consumptionService;

    @GetMapping("/overview")
    public Result overview() {
        Map<String, Object> data = new HashMap<>();
        
        // 用户总数
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        userWrapper.eq("role", "user");
        userWrapper.eq("status", 1);
        long userCount = userService.count(userWrapper);
        data.put("userCount", userCount);
        
        // 台球桌总数
        QueryWrapper<BilliardTable> tableWrapper = new QueryWrapper<>();
        long tableCount = tableService.count(tableWrapper);
        data.put("tableCount", tableCount);
        
        // 可用台球桌数
        QueryWrapper<BilliardTable> availableWrapper = new QueryWrapper<>();
        availableWrapper.eq("status", 1);
        long availableTableCount = tableService.count(availableWrapper);
        data.put("availableTableCount", availableTableCount);
        
        // 今日预约数
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        QueryWrapper<Reservation> todayResWrapper = new QueryWrapper<>();
        todayResWrapper.ge("start_time", startOfDay);
        todayResWrapper.le("end_time", endOfDay);
        long todayReservationCount = reservationService.count(todayResWrapper);
        data.put("todayReservationCount", todayReservationCount);
        
        // 今日营业额
        QueryWrapper<Consumption> todayConWrapper = new QueryWrapper<>();
        todayConWrapper.ge("create_time", startOfDay);
        todayConWrapper.le("create_time", endOfDay);
        List<Consumption> todayConsumptions = consumptionService.list(todayConWrapper);
        BigDecimal todayRevenue = todayConsumptions.stream()
                .map(Consumption::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("todayRevenue", todayRevenue);
        
        // 本月营业额
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        QueryWrapper<Consumption> monthConWrapper = new QueryWrapper<>();
        monthConWrapper.ge("create_time", startOfMonth);
        List<Consumption> monthConsumptions = consumptionService.list(monthConWrapper);
        BigDecimal monthRevenue = monthConsumptions.stream()
                .map(Consumption::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("monthRevenue", monthRevenue);
        
        // 预约状态分布
        QueryWrapper<Reservation> resWrapper = new QueryWrapper<>();
        resWrapper.ge("start_time", startOfDay);
        List<Reservation> allReservations = reservationService.list(resWrapper);
        Map<Integer, Long> statusDistribution = allReservations.stream()
                .collect(Collectors.groupingBy(Reservation::getStatus, Collectors.counting()));
        data.put("reservationStatusDistribution", statusDistribution);
        
        // 消费类型分布
        QueryWrapper<Consumption> conWrapper = new QueryWrapper<>();
        conWrapper.ge("create_time", startOfMonth);
        List<Consumption> allMonthConsumptions = consumptionService.list(conWrapper);
        Map<String, BigDecimal> consumptionByType = allMonthConsumptions.stream()
                .collect(Collectors.groupingBy(Consumption::getType, Collectors.reducing(BigDecimal.ZERO, Consumption::getAmount, BigDecimal::add)));
        data.put("consumptionByType", consumptionByType);
        
        // 最近7天预约趋势
        Map<String, Long> reservationTrend = new HashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = LocalDateTime.now().minusDays(i).withHour(23).withMinute(59).withSecond(59);
            QueryWrapper<Reservation> dayWrapper = new QueryWrapper<>();
            dayWrapper.ge("start_time", dayStart);
            dayWrapper.le("end_time", dayEnd);
            long count = reservationService.count(dayWrapper);
            String dateKey = dayStart.toLocalDate().toString();
            reservationTrend.put(dateKey, count);
        }
        data.put("reservationTrend", reservationTrend);
        
        // 最近7天营业额趋势
        Map<String, BigDecimal> revenueTrend = new HashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = LocalDateTime.now().minusDays(i).withHour(23).withMinute(59).withSecond(59);
            QueryWrapper<Consumption> dayWrapper = new QueryWrapper<>();
            dayWrapper.ge("create_time", dayStart);
            dayWrapper.le("create_time", dayEnd);
            List<Consumption> dayConsumptions = consumptionService.list(dayWrapper);
            BigDecimal revenue = dayConsumptions.stream()
                    .map(Consumption::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            String dateKey = dayStart.toLocalDate().toString();
            revenueTrend.put(dateKey, revenue);
        }
        data.put("revenueTrend", revenueTrend);
        
        return Result.success(data);
    }
}
