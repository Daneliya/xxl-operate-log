package com.xxl.operate.log.service.impl;

import com.xxl.operate.log.entity.User;
import com.xxl.operate.log.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @auther xxl
 * @date 2026/1/13 22:01
 */
@Service
public class UserServiceImpl implements UserService {

    /**
     * 核心注解：SpEL模板解析动态日志
     * content："修改用户信息，用户ID：#{userId}，用户名：#{user.name}，年龄：#{user.age}"
     */
    @Override
    public boolean updateUser(User user) {
        // 模拟业务逻辑：修改用户信息
        System.out.println("执行修改用户逻辑：userId=" + user.getUserId() + ", user=" + user);
        return true;
    }
}
