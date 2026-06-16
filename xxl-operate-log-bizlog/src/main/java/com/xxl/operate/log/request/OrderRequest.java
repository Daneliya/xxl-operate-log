package com.xxl.operate.log.request;

import lombok.Data;

/**
 * 订单请求体
 *
 * @auther xxl
 * @date 2026/1/13 21:59
 */
@Data
public class OrderRequest {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 价格
     */
    private Double price;

    /**
     * 数量
     */
    private Long number;
}