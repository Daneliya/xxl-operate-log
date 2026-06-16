package com.xxl.operate.log.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 *
 * @auther xxl
 * @date 2026/1/13 21:49
 */
@Data
public class OperateLogEntity {

    /**
     * 操作人ID（从上下文获取）
     */
    private String operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 业务模块
     */
    private String module;

    /**
     * 操作类型
     */
    private String operateType;

    /**
     * 日志内容（SpEL解析后的最终内容）
     */
    private String content;

    /**
     * 请求参数（JSON格式）
     */
    private String requestParams;

    /**
     * 返回值（JSON格式）
     */
    private String responseResult;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 请求IP
     */
    private String requestIp;

    /**
     * 操作方法（类名+方法名）
     */
    private String operateMethod;
}
