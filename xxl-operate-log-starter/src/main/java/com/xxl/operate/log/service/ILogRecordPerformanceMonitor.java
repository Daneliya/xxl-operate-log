package com.xxl.operate.log.service;

import org.springframework.util.StopWatch;

/**
 * @author xxl
 * @date 2026/1/15 14:42
 */
public interface ILogRecordPerformanceMonitor {

    void print(StopWatch stopWatch);

    String MONITOR_NAME = "log-record-performance";
    String MONITOR_TASK_BEFORE_EXECUTE = "before-execute";
    String MONITOR_TASK_AFTER_EXECUTE = "after-execute";
}
