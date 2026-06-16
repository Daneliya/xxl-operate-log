package com.xxl.operate.log.annotation;

import com.xxl.operate.log.enums.BusinessType;
import com.xxl.operate.log.enums.OperatorType;

import java.lang.annotation.*;

/**
 * 操作日志注解（AOP切入点）
 * SpEL表达式格式：#{参数名.属性名} 或 #{参数名}，如：#{user.id}、#{orderNo}
 *
 * @author xxl
 * @date 2026/1/13 16:49
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperateLog {

    /**
     * 操作日志的类型，记录操作模块，比如：用户管理、活动管理
     */
    String type() default "";

    /**
     * 日志的子类型，细分，比如用户添加，用户修改
     */
    String subType() default "";

    /**
     * 方法执行成功后的日志模版（支持SpEL）
     */
    String success();

    /**
     * 方法执行失败后的日志模版（支持SpEL）
     */
    String fail() default "";

    /**
     * 操作类型（如：新增、修改、删除、查询）
     */
    BusinessType operationType() default BusinessType.OTHER;

//    /**
//     * 日志内容模板（支持SpEL），如："修改用户信息，用户ID：#{userId}，用户名：#{user.name}"
//     */
//    String content() default "";

    /**
     * 是否记录请求参数（默认记录）
     */
    boolean recordParams() default true;

    /**
     * 是否记录返回结果（默认不记录，避免敏感数据）
     */
    boolean recordResult() default false;

    /**
     * 是否忽略异常（默认不忽略，异常时也记录日志）
     */
    boolean ignoreException() default false;

    /**
     * 操作人类别
     */
    OperatorType operatorType() default OperatorType.MANAGE;
}
