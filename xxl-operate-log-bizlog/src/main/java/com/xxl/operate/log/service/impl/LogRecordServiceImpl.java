package com.xxl.operate.log.service.impl;

import cn.hutool.json.JSONUtil;
import com.mzt.logapi.beans.LogRecord;
import com.mzt.logapi.service.ILogRecordService;
import com.xxl.operate.log.entity.OperateLog;
import com.xxl.operate.log.service.OperateLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author xxl
 * @date 2026/1/14 15:05
 */
@Service
public class LogRecordServiceImpl implements ILogRecordService, OperateLogService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void record(LogRecord logRecord) {
        OperateLog operateLog = new OperateLog();
//        operateLog.setId((Long) logRecord.getId());
        operateLog.setTenant(logRecord.getTenant());
        operateLog.setType(logRecord.getType());
        operateLog.setSubType(logRecord.getSubType());
        operateLog.setBizNo(logRecord.getBizNo());
        operateLog.setOperatorName(logRecord.getOperator());
        operateLog.setAction(logRecord.getAction());
//        operateLog.setFail(logRecord.isFail() ? 1 : 2);
        operateLog.setFail(logRecord.isFail());
        operateLog.setCreateTime(logRecord.getCreateTime());
        operateLog.setExtra(logRecord.getExtra());
        operateLog.setCodeVariable(JSONUtil.toJsonStr(logRecord.getCodeVariable()));
//        operateLog.setCodeVariable(logRecord.getCodeVariable());
        mongoTemplate.insert(operateLog);
    }

    @Override
    public List<LogRecord> queryLog(String bizNo, String type) {
        return List.of();
    }

    @Override
    public List<LogRecord> queryLogByBizNo(String bizNo, String type, String subType) {
        return List.of();
    }
}
