package com.billiard.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.billiard.entity.User;

public interface UserService extends IService<User> {
    User login(String username, String password);
}
