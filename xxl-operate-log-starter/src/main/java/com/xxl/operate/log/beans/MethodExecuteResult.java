package com.xxl.operate.log.beans;

import lombok.Getter;

import java.lang.reflect.Method;

/**
 * @author xxl
 * @date 2026/1/15 11:30
 */
@Getter
public class MethodExecuteResult {

    private boolean success;
    private Throwable throwable;
    private String errorMsg;

    private Object result;
    private final Method method;
    private final Object[] args;
    private final Class<?> targetClass;

    public MethodExecuteResult(Method method, Object[] args, Class<?> targetClass) {
        this.method = method;
        this.args = args;
        this.targetClass = targetClass;
    }
}
