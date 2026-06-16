package com.xxl.operate.log.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxl.operate.log.entity.Order;
import com.xxl.operate.log.mapper.OrderMapper;
import com.xxl.operate.log.service.OrderService;
import org.springframework.stereotype.Service;

/**
 * 订单服务实现类
 *
 * @author xxl
 * @date 2026/1/14
 */
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
}
