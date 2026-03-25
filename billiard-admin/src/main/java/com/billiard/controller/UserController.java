//package com.billiard.controller;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
//import com.billiard.common.Result;
//import com.billiard.entity.User;
//import com.billiard.service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/users")
//@CrossOrigin(origins = "*")
//public class UserController {
//
//    @Autowired
//    private UserService userService;
//
//    @GetMapping
//    public Result list(
//            @RequestParam(defaultValue = "1") Integer pageNum,
//            @RequestParam(defaultValue = "10") Integer pageSize,
//            @RequestParam(required = false) String keyword,
//            @RequestParam(required = false) String role) {
//        Page<User> page = new Page<>(pageNum, pageSize);
//        QueryWrapper<User> wrapper = new QueryWrapper<>();
//        if (keyword != null && !keyword.isEmpty()) {
//            wrapper.and(w -> w.like("username", keyword).or().like("nickname", keyword).or().like("phone", keyword));
//        }
//        if (role != null && !role.isEmpty()) {
//            wrapper.eq("role", role);
//        }
//        wrapper.orderByDesc("create_time");
//        Page<User> result = userService.page(page, wrapper);
//        return Result.success(result);
//    }
//
//    @GetMapping("/all")
//    public Result listAll() {
//        QueryWrapper<User> wrapper = new QueryWrapper<>();
//        wrapper.eq("status", 1);
//        wrapper.eq("role", "user");
//        List<User> list = userService.list(wrapper);
//        return Result.success(list);
//    }
//
//    @GetMapping("/{id}")
//    public Result getById(@PathVariable Long id) {
//        User user = userService.getById(id);
//        return Result.success(user);
//    }
//
//    @PostMapping
//    public Result add(@RequestBody User user) {
//        userService.save(user);
//        return Result.success("添加成功");
//    }
//
//    @PutMapping
//    public Result update(@RequestBody User user) {
//        userService.updateById(user);
//        return Result.success("更新成功");
//    }
//
//    @DeleteMapping("/{id}")
//    public Result delete(@PathVariable Long id) {
//        userService.removeById(id);
//        return Result.success("删除成功");
//    }
//}



package com.billiard.controller;

import com.billiard.common.Result;
import com.billiard.entity.User;
import com.billiard.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;

/**
 * 用户控制器 - 包含权限控制
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户列表
     * 普通用户只能看自己的信息
     * 管理员和老板可以看所有用户
     */
    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long userId = (Long) request.getAttribute("userId");

        if ("user".equals(role)) {
            // 普通用户只能看自己
            User user = userService.getById(userId);
            return Result.success(Arrays.asList(user));
        }
        // 管理员和老板看全部
        return Result.success(userService.list());
    }

    /**
     * 根据ID获取用户
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long userId = (Long) request.getAttribute("userId");

        // 普通用户只能查看自己的信息
        if ("user".equals(role) && !id.equals(userId)) {
            return Result.error("无权查看他人信息");
        }

        User user = userService.getById(id);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     * 普通用户只能修改自己的信息
     */
    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody User user, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        Long userId = (Long) request.getAttribute("userId");

        // 普通用户只能修改自己的信息
        if ("user".equals(role) && !id.equals(userId)) {
            return Result.error("无权修改他人信息");
        }

        user.setId(id);
        userService.updateById(user);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     * 普通用户无权删除
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");

        // 普通用户无权删除
        if ("user".equals(role)) {
            return Result.error("普通用户无权删除用户");
        }

        userService.removeById(id);
        return Result.success("删除成功");
    }
}
