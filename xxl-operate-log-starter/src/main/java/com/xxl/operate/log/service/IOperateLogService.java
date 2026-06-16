package com.xxl.operate.log.service;

import com.xxl.operate.log.beans.OperateLogRecord;

/**
 * 日志持久化接口（业务工程实现该接口，自定义存储方式：MySQL/ES/Redis等）
 *
 * @author xxl
 * @date 2026/1/13 17:06
 */
public interface IOperateLogService {

    /**
     * 保存操作日志
     *
     * @param logDTO 日志DTO
     */
    void saveOperateLog(OperateLogRecord logDTO);
}
