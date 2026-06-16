package com.xxl.operate.log.service.impl;

import com.xxl.operate.log.service.ILogRecordPerformanceMonitor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

/**
 * 默认日志记录性能监控实现类
 * <p>
 * 提供日志记录性能监控的默认实现，用于打印日志记录过程的性能信息
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 14:42
 */
@Slf4j
public class DefaultLogRecordPerformanceMonitor implements ILogRecordPerformanceMonitor {

    /**
     * 打印性能监控信息
     * <p>
     * 将StopWatch收集的性能监控信息以调试级别日志打印出来
     * </p>
     *
     * @param stopWatch Spring的StopWatch对象，包含了性能监控信息
     */
    @Override
    public void print(StopWatch stopWatch) {
        // 以调试级别日志打印性能监控信息
        log.debug("LogRecord performance={}", stopWatch.prettyPrint());
    }
}

