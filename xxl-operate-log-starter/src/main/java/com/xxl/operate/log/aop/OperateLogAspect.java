package com.xxl.operate.log.aop;

import com.alibaba.fastjson.JSON;
import com.xxl.operate.log.annotation.OperateLog;
import com.xxl.operate.log.beans.MethodExecuteResult;
import com.xxl.operate.log.beans.OperateLogRecord;
import com.xxl.operate.log.service.IOperateLogService;
import com.xxl.operate.log.support.parse.LogRecordValueParser;
import com.xxl.operate.log.util.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 操作日志AOP切面（环绕通知记录全量日志）
 *
 * @author xxl
 * @date 2026/1/13 17:08
 */
@Slf4j
@Aspect
public class OperateLogAspect extends LogRecordValueParser {

    @Autowired(required = false)
    private IOperateLogService operateLogService;

    /**
     * 切入点：拦截所有标注@OperateLog的方法
     */
    @Pointcut("@annotation(com.xxl.operate.log.annotation.OperateLog)")
    public void operateLogPointcut() {
    }

    /**
     * 环绕通知：执行方法前后记录日志
     */
    @Around("operateLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 1. 初始化日志DTO
        OperateLogRecord operateLogRecord = new OperateLogRecord();
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            // 2. 执行目标方法
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e; // 抛出异常，不影响业务流程
        } finally {
            // 3. 无论是否异常，记录日志（异步执行，避免阻塞业务）
            try {
                this.fillLogInfo(joinPoint, operateLogRecord, result, exception, startTime);
                // 异步保存日志（生产环境建议用线程池/消息队列）
                new Thread(() -> {
                    if (Objects.nonNull(operateLogService)) {
                        operateLogService.saveOperateLog(operateLogRecord);
                    } else {
                        log.warn("OperateLogService 未实现，日志未持久化：{}", JSON.toJSONString(operateLogRecord));
                    }
                }).start();
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
    }

    /**
     * 填充日志信息
     */
    public void fillLogInfo(ProceedingJoinPoint joinPoint, OperateLogRecord operateLogRecord,
                            Object result, Exception exception, long startTime) throws Throwable {
        // 3.1 获取目标方法和注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperateLog operateLogAnnotation = method.getAnnotation(OperateLog.class);
        Object[] args = new Object[]{joinPoint.getArgs()};
        Object targetClass = joinPoint.getTarget();
        MethodExecuteResult methodExecuteResult = new MethodExecuteResult(method, args, targetClass.getClass());
        Map<String, String> functionNameAndReturnMap = new HashMap<>();

//        try {
//            operations = logRecordOperationSource.computeLogRecordOperations(method, targetClass);
//            List<String> spElTemplates = getBeforeExecuteFunctionTemplate(operations);
//            functionNameAndReturnMap = processBeforeExecuteFunctionTemplate(spElTemplates, targetClass, method, args);
//        } catch (Exception e) {
//            log.error("log record parse before function exception", e);
//        } finally {
//            stopWatch.stop();
//        }

        // 3.2 基础信息填充
        operateLogRecord.setType(operateLogAnnotation.type());
        operateLogRecord.setSubType(operateLogAnnotation.subType());
        operateLogRecord.setOperateTime(LocalDateTime.now());
        operateLogRecord.setCostTime(System.currentTimeMillis() - startTime);

        // 3.3 操作人信息（生产环境从登录上下文获取，如Token/Session）
        UserContextHolder.UserInfo currentUser = UserContextHolder.getUser();
        if (currentUser != null) {
            operateLogRecord.setTenantId(currentUser.getTenantId());
            operateLogRecord.setOperatorId(currentUser.getUserId());
            operateLogRecord.setOperatorName(currentUser.getUserName());
        }

        // 3.4 请求上下文信息（仅Web环境）
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            operateLogRecord.setClientIp(request.getRemoteAddr());
            operateLogRecord.setRequestUrl(request.getRequestURI());
            operateLogRecord.setRequestMethod(request.getMethod());
            operateLogRecord.setClientIp(request.getRemoteAddr());
            operateLogRecord.setServerIp(getServerIp());
            // 可选：解析浏览器信息
            operateLogRecord.setClientBrowser(request.getHeader("User-Agent"));
        }

        // 3.5 填充操作方法（类名+方法名）
        operateLogRecord.setOperateMethod(method.getDeclaringClass().getName() + "." + method.getName());

        // 3.6 请求参数（按需记录）
        requestParamsExecute(operateLogAnnotation, operateLogRecord, methodExecuteResult, functionNameAndReturnMap);
//            String content = SpelParserUtil.parse(operateLogAnnotation.content(), method, joinPoint.getArgs());
//            String content = SpelParserUtil.parseParamsToJson(method, joinPoint.getArgs());

//            operateLogRecord.setRequestParams(content);

//            Object[] args = joinPoint.getArgs();
//            try {
//                operateLogRecord.setRequestParams(JSON.toJSONString(args));
//            } catch (Exception e) {
//                operateLogRecord.setRequestParams("参数序列化失败");
//            }

        // 3.7 返回结果（按需记录）
        if (operateLogAnnotation.recordResult() && Objects.nonNull(result)) {
            try {
                operateLogRecord.setResponseResult(JSON.toJSONString(result));
            } catch (Exception e) {
                operateLogRecord.setResponseResult("结果序列化失败");
            }
        }

        // 3.8 操作状态 & 异常信息
        if (Objects.nonNull(exception)) {
            operateLogRecord.setStatus(0); // 失败
            operateLogRecord.setExceptionMsg(exception.getMessage()); // 截断过长异常
        } else {
            operateLogRecord.setStatus(1); // 成功
        }

//        List<String> spElTemplates = getSpElTemplates(operateLogRecord, action);
//        String operatorIdFromService = getOperatorIdFromServiceAndPutTemplate(operateLogRecord, spElTemplates);
//        Map<String, String> expressionValues = LogRecordValueParser.processTemplate(spElTemplates, methodExecuteResult, functionNameAndReturnMap);
    }

    /**
     * 请求参数解析
     * <p>
     * 当方法执行成功时，根据日志记录操作配置记录成功日志
     * </p>
     *
     * @param operateLogAnnotation     日志注解
     * @param operateLogRecord         日志记录操作
     * @param methodExecuteResult      方法执行结果
     * @param functionNameAndReturnMap 函数名和返回值映射
     */
    private void requestParamsExecute(OperateLog operateLogAnnotation, OperateLogRecord operateLogRecord, MethodExecuteResult methodExecuteResult, Map<String, String> functionNameAndReturnMap) {
        // 若存在 isSuccess 条件模版，解析出成功/失败的模版
        if (StringUtils.isEmpty(operateLogAnnotation.success())) {
            // 没有日志内容则忽略
            return;
        }
        try {
            String action = operateLogAnnotation.success();
            // 获取SpEL模板
            List<String> spElTemplates = getSpElTemplates(operateLogRecord, action);
            // 处理模板，获取表达式值
            Map<String, String> expressionValues = processTemplate(spElTemplates, methodExecuteResult, functionNameAndReturnMap);
            operateLogRecord.setSuccess(expressionValues.get(operateLogAnnotation.success()));
        } catch (Exception t) {
            log.error("log record execute exception", t);
            // 如果加入事务，则抛出异常；否则仅记录错误日志
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }

    /**
     * 获取服务端IP
     */
    private String getServerIp() {
        try {
            return java.net.InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private List<String> getSpElTemplates(OperateLogRecord operation, String... actions) {
        List<String> spElTemplates = new ArrayList<>();
//        spElTemplates.add(operation.getType());
//        spElTemplates.add(operation.getSubType());
//        spElTemplates.add(operation.getOperateType());
        spElTemplates.addAll(Arrays.asList(actions));
        return spElTemplates;
    }


//    private String getOperatorIdFromServiceAndPutTemplate(OperateLogRecord operation, List<String> spElTemplates) {
//
//        String realOperatorId = "";
//        if (StringUtils.isEmpty(operation.getOperatorId())) {
//            realOperatorId = operatorGetService.getUser().getOperatorId();
//            if (StringUtils.isEmpty(realOperatorId)) {
//                throw new IllegalArgumentException("[LogRecord] operator is null");
//            }
//        } else {
//            spElTemplates.add(operation.getOperatorId());
//        }
//        return realOperatorId;
//    }
}
