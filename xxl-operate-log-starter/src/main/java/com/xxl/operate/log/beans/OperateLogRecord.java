package com.xxl.operate.log.beans;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 操作日志数据传输对象（对应数据库表结构）
 *
 * @author xxl
 * @date 2026/1/13 17:05
 */
@Data
public class OperateLogRecord {

    /**
     * 日志ID（主键）
     */
    private Long logId;

    /**
     * 租户ID
     */
    private Integer tenantId;

    /**
     * 成功描述（支持 spel 语法）
     */
    private String success;

    /**
     * 失败描述（支持 spel 语法）
     */
    private String fail;

    /**
     * 操作日志的类型，记录操作模块，比如：用户管理、活动管理
     */
    @NotBlank(message = "type required")
    @Length(max = 200, message = "type max length is 200")
    private String type;

    /**
     * 日志的子类型，细分，比如用户添加，用户修改
     */
    @NotBlank(message = "subType required")
    @Length(max = 200, message = "subType max length is 200")
    private String subType;

    /**
     * 操作人ID
     */
    private Integer operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 操作类型
     * {@link com.xxl.operate.log.enums.BusinessType}
     */
    private String operateType;

    /**
     * 请求URL
     */
    private String requestUrl;

    /**
     * 请求方式（GET/POST/PUT/DELETE）
     */
    private String requestMethod;

    /**
     * 请求参数（JSON格式）
     */
    private String requestParams;

    /**
     * 返回结果（JSON格式）
     */
    private String responseResult;

    /**
     * 操作状态（0-失败，1-成功）
     */
    private Integer status;

    /**
     * 异常信息（失败时记录）
     */
    private String exceptionMsg;

    /**
     * 操作耗时（毫秒）
     */
    private Long costTime;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 客户端浏览器（可选）
     */
    private String clientBrowser;

    /**
     * 操作方法（类名+方法名）
     */
    private String operateMethod;

    /**
     * 服务端IP
     */
    private String serverIp;
}
