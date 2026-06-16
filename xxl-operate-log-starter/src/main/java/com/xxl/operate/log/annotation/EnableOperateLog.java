package com.xxl.operate.log.annotation;

import com.xxl.operate.log.support.LogRecordConfigureSelector;
import org.springframework.context.annotation.AdviceMode;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 操作日志启动入口注解
 *
 * @author xxl
 * @date 2026/1/14 08:56
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({LogRecordConfigureSelector.class})
public @interface EnableOperateLog {

    /**
     * 租户
     */
    String tenant();

    /**
     * 模式
     */
    AdviceMode mode() default AdviceMode.PROXY;
}
