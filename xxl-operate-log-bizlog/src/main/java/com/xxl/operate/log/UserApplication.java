package com.xxl.operate.log;

import com.mzt.logapi.starter.annotation.EnableLogRecord;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动类
 *
 * @author xxl
 * @date 2026/1/13 17:25
 */
@EnableLogRecord(tenant = "com.xxl.test")
@SpringBootApplication
@MapperScan("com.xxl.operate.log.mapper")
public class UserApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
