package com.xxl.operate.log.service;

import com.mzt.logapi.service.IParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 订单解析函数
 * <p>
 * 自定义函数示例，用于解析订单信息
 * 函数名为 ORDER，在日志注解中使用 {ORDER{#order.orderId}} 调用
 * </p>
 *
 * @author xxl
 * @date 2026/6/16
 */
@Slf4j
@Component
public class OrderParseFunction implements IParseFunction {

    /**
     * 是否在方法执行前执行
     * <p>
     * 返回 true 表示在方法执行前执行，false 表示在方法执行后执行
     * </p>
     *
     * @return true 表示在方法执行前执行
     */
    @Override
    public boolean executeBefore() {
        return true;
    }

    /**
     * 获取函数名称
     * <p>
     * 返回函数名，用于在日志注解中引用
     * </p>
     *
     * @return 函数名
     */
    @Override
    public String functionName() {
        return "ORDER";
    }

    /**
     * 执行函数逻辑
     * <p>
     * 根据订单ID生成订单信息描述
     * </p>
     *
     * @param value 函数入参，可以是订单ID或订单对象
     * @return 订单信息描述
     */
    @Override
    public String apply(Object value) {
        if (value == null) {
            return "";
        }
        
        String orderId = value.toString();
        if (!StringUtils.hasText(orderId)) {
            return "";
        }
        
        // 这里可以调用服务查询订单详情，这里简化为直接返回描述
        return "订单号".concat("(").concat(orderId).concat(")");
    }
}