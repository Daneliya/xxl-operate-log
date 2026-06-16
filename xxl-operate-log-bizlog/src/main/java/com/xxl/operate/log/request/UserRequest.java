package com.xxl.operate.log.request;

import lombok.Data;

/**
 * 用户请求体
 *
 * @auther xxl
 * @date 2026/1/13 21:59
 */
@Data
public class UserRequest {

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 手机号码
     */
    private String phone;
}