package com.xxl.operate.log.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.operate.log.entity.User;
import com.xxl.operate.log.mapper.UserMapper;
import com.xxl.operate.log.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 *
 * @author xxl
 * @date 2026/1/14
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
}
