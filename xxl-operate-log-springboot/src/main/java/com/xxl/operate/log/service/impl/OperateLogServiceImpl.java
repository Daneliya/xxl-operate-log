package com.xxl.operate.log.service.impl;

import com.xxl.operate.log.beans.OperateLogRecord;
import com.xxl.operate.log.service.IOperateLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 日志持久化实现
 *
 * @author xxl
 * @date 2026/1/13 17:17
 */
@Slf4j
@Service
public class OperateLogServiceImpl implements IOperateLogService {

    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void saveOperateLog(OperateLogRecord operateLogRecord) {
        log.info("保存操作日志：{}", operateLogRecord);
        mongoTemplate.save(operateLogRecord);
    }
}
