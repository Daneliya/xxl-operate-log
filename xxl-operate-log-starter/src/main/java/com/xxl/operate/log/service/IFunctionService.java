package com.xxl.operate.log.service;

/**
 * @author xxl
 * @date 2026/1/15 11:19
 */
public interface IFunctionService {

    String apply(String functionName, Object value);

    boolean beforeFunction(String functionName);
}
