package com.xxl.operate.log.config;

import com.xxl.operate.log.aop.OperateLogAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring Boot 自动配置类（starter核心：无需业务工程手动配置）
 *
 * @author xxl
 * @date 2026/1/13 17:09
 */
@Configuration
@EnableAspectJAutoProxy(proxyTargetClass = true) // 开启AOP代理
public class OperateLogAutoConfiguration {

    /**
     * 注册日志切面Bean
     */
    @Bean
    public OperateLogAspect operateLogAspect() {
        return new OperateLogAspect();
    }
}
