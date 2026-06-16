package com.xxl.operate.log.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.mzt.logapi.starter.annotation.DiffLogField;
import lombok.Data;

/**
 * 订单实体
 *
 * @auther xxl
 * @date 2026/1/13 21:59
 */
@Data
@TableName("x_order")
public class Order {

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    private Long orderId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 产品名称
     */
    @DiffLogField(name = "产品名称")
    private String productName;

    /**
     * 价格
     */
    @DiffLogField(name = "价格")
    private Double price;

    /**
     * 数量
     */
    @DiffLogField(name = "数量")
    private Long number;
}