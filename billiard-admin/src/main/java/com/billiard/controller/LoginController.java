package com.billiard.controller;

import com.billiard.common.Result;
import com.billiard.dto.LoginDTO;
import com.billiard.entity.User;
import com.billiard.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO dto) {
        User user = userService.login(dto.getUsername(), dto.getPassword());
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }

    @GetMapping("/logout")
    public Result logout() {
        return Result.success("退出成功");
    }

    @GetMapping("/currentUser")
    public Result getCurrentUser(@RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId != null) {
            User user = userService.getById(userId);
            return Result.success(user);
        }
        return Result.error("未登录");
    }
}
