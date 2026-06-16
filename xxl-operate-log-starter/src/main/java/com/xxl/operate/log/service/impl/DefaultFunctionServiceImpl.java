package com.xxl.operate.log.service.impl;

import com.xxl.operate.log.service.IFunctionService;
import com.xxl.operate.log.service.IParseFunction;

/**
 * 默认函数服务实现类
 * <p>
 * 提供函数解析和执行的默认实现，通过ParseFunctionFactory获取具体的函数实现
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:20
 */
public class DefaultFunctionServiceImpl implements IFunctionService {

    /**
     * 函数解析工厂
     * <p>
     * 用于获取各种函数的具体实现
     * </p>
     */
    private final ParseFunctionFactory parseFunctionFactory;

    /**
     * 构造函数
     * <p>
     * 通过依赖注入获取ParseFunctionFactory实例
     * </p>
     *
     * @param parseFunctionFactory 函数解析工厂
     */
    public DefaultFunctionServiceImpl(ParseFunctionFactory parseFunctionFactory) {
        this.parseFunctionFactory = parseFunctionFactory;
    }

    /**
     * 执行指定函数
     * <p>
     * 根据函数名获取对应的函数实现，然后执行函数并返回结果
     * 如果函数不存在，则直接返回值的字符串表示
     * </p>
     *
     * @param functionName 函数名
     * @param value        函数参数值
     * @return 函数执行结果
     */
    @Override
    public String apply(String functionName, Object value) {
        // 根据函数名获取函数实现
        IParseFunction function = parseFunctionFactory.getFunction(functionName);
        // 如果函数不存在，直接返回值的字符串表示
        if (function == null) {
            return value.toString();
        }
        // 执行函数并返回结果
        return function.apply(value);
    }

    /**
     * 判断函数是否为前置函数
     * <p>
     * 前置函数是指在方法执行前需要执行的函数
     * </p>
     *
     * @param functionName 函数名
     * @return 是否为前置函数
     */
    @Override
    public boolean beforeFunction(String functionName) {
        // 委托给ParseFunctionFactory判断
        return parseFunctionFactory.isBeforeFunction(functionName);
    }
}
