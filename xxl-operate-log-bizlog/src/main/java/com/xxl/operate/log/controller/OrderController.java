package com.xxl.operate.log.controller;

import cn.hutool.core.util.ObjectUtil;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import com.xxl.operate.log.entity.Order;
import com.xxl.operate.log.entity.User;
import com.xxl.operate.log.exception.ErrorCode;
import com.xxl.operate.log.request.OrderRequest;
import com.xxl.operate.log.result.BaseResponse;
import com.xxl.operate.log.result.ResultUtils;
import com.xxl.operate.log.service.OrderService;
import com.xxl.operate.log.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单控制器
 *
 * @author xxl
 * @date 2026/1/14 09:37
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     */
    @LogRecord(
            type = "order",
            subType = "createOrder",
            bizNo = "{{#order.orderId}}",
            success = "{{#user.userName}}下了一个订单，购买了商品「{{#orderRequest.productName}}」",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#orderRequest.toString()}}"
    )
    @PostMapping("/createOrder")
    public BaseResponse<?> createOrder(@RequestBody OrderRequest orderRequest) {
        User user = userService.getById(orderRequest.getUserId());
        if (ObjectUtil.isEmpty(user)) {
            return ResultUtils.error(ErrorCode.NOT_FOUND_ERROR, "未查询到用户信息");
        }
        LogRecordContext.putVariable("user", user);

        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setProductName(orderRequest.getProductName());
        order.setPrice(orderRequest.getPrice());
        order.setNumber(orderRequest.getNumber());
        boolean saved = orderService.save(order);
        if (saved) {
            LogRecordContext.putVariable("order", order);
            return ResultUtils.success(order);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 更新订单
     */
    @LogRecord(
            type = "order",
            subType = "updateOrder",
            bizNo = "{{#newOrder.orderId}}",
            success = "{{#user.userName}}修改了订单{_DIFF{#oldOrder, #newOrder}}",
//            success = "修改了订单{_DIFF{#oldOrder, #newOrder}}",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#newOrder.toString()}}"
    )
    @PostMapping("/updateOrder")
    public BaseResponse<?> updateOrder(@RequestBody Order newOrder) {
        User user = userService.getById(newOrder.getUserId());
        if (ObjectUtil.isEmpty(user)) {
            return ResultUtils.error(ErrorCode.NOT_FOUND_ERROR, "未查询到用户信息");
        }
        LogRecordContext.putVariable("user", user);

        Order oldOrder = orderService.getById(newOrder.getOrderId());
        LogRecordContext.putVariable("oldOrder", oldOrder);

        Order saveOrder = orderService.getById(newOrder.getOrderId());
        saveOrder.setProductName(newOrder.getProductName());
        saveOrder.setPrice(newOrder.getPrice());
        saveOrder.setNumber(newOrder.getNumber());
        boolean saved = orderService.updateById(saveOrder);
        if (saved) {
            return ResultUtils.success(saveOrder);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 自定义函数测试接口
     * 使用自定义函数 ORDER 解析订单信息
     */
    @LogRecord(
            type = "order",
            subType = "customFunction",
            bizNo = "{{#order.orderId}}",
            success = "{{#user.userName}}下了一个订单，购买了商品「{{#order.productName}}」，订单信息：{ORDER{#order.orderId}}",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#order.toString()}}"
    )
    @PostMapping("/customFunction")
    public BaseResponse<?> customFunction(@RequestBody OrderRequest orderRequest) {
        User user = userService.getById(orderRequest.getUserId());
        LogRecordContext.putVariable("user", user);

        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setProductName(orderRequest.getProductName());
        order.setPrice(orderRequest.getPrice());
        order.setNumber(orderRequest.getNumber());
        boolean saved = orderService.save(order);
        if (saved) {
            LogRecordContext.putVariable("order", order);
            return ResultUtils.success(order);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 多条日志记录测试接口
     * 同时记录订单日志和用户日志
     */
    @LogRecord(
            type = "order",
            subType = "MANAGER_VIEW",
            bizNo = "{{#order.orderId}}",
            success = "{{#user.userName}}下了一个订单，购买了商品「{{#order.productName}}」，下单结果:{{#_ret}}",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#order.toString()}}"
    )
    @LogRecord(
            type = "user",
            subType = "USER_VIEW",
            bizNo = "{{#order.orderId}}",
            success = "{{#user.userName}}下了一个订单，购买了商品「{{#order.productName}}」，下单结果:{{#_ret}}",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」"
    )
    @PostMapping("/multipleLogs")
    public BaseResponse<?> multipleLogs(@RequestBody OrderRequest orderRequest) {
        User user = userService.getById(orderRequest.getUserId());
        LogRecordContext.putVariable("user", user);

        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setProductName(orderRequest.getProductName());
        order.setPrice(orderRequest.getPrice());
        order.setNumber(orderRequest.getNumber());
        boolean saved = orderService.save(order);
        if (saved) {
            LogRecordContext.putVariable("order", order);
            return ResultUtils.success(order);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 用户DIFF功能测试接口
     * 演示用户信息的差异对比
     */
    @LogRecord(
            type = "user",
            subType = "diffUser",
            bizNo = "{{#newUser.userId}}",
            success = "修改了用户信息{_DIFF{#oldUser, #newUser}}",
            fail = "修改失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#newUser.toString()}}"
    )
    @PostMapping("/diffUser")
    public BaseResponse<?> diffUser(@RequestBody User newUser) {
        User oldUser = userService.getById(newUser.getUserId());
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, oldUser);
        LogRecordContext.putVariable("newUser", newUser);

        boolean updated = userService.updateById(newUser);
        if (updated) {
            return ResultUtils.success(newUser);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }

    /**
     * 条件日志记录测试接口
     * 根据条件决定是否记录日志
     */
    @LogRecord(
            type = "order",
            subType = "conditionalLog",
            bizNo = "{{#order.orderId}}",
            success = "{{#user.userName}}下了一个订单，购买了商品「{{#order.productName}}」",
            fail = "创建失败，失败原因：「{{#_errorMsg}}」",
            extra = "{{#order.toString()}}",
            condition = "{{#orderRequest.price > 100}}"
    )
    @PostMapping("/conditionalLog")
    public BaseResponse<?> conditionalLog(@RequestBody OrderRequest orderRequest) {
        User user = userService.getById(orderRequest.getUserId());
        LogRecordContext.putVariable("user", user);

        Order order = new Order();
        order.setUserId(orderRequest.getUserId());
        order.setProductName(orderRequest.getProductName());
        order.setPrice(orderRequest.getPrice());
        order.setNumber(orderRequest.getNumber());
        boolean saved = orderService.save(order);
        if (saved) {
            LogRecordContext.putVariable("order", order);
            return ResultUtils.success(order);
        }
        return ResultUtils.error(ErrorCode.OPERATION_ERROR);
    }
}
