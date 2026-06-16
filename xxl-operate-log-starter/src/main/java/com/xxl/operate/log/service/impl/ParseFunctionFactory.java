package com.xxl.operate.log.service.impl;

import com.xxl.operate.log.service.IParseFunction;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 解析函数工厂类
 * <p>
 * 用于管理和获取各种解析函数的实例
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:20
 */
public class ParseFunctionFactory {

    /**
     * 所有解析函数的映射
     * <p>
     * Key: 函数名
     * Value: 解析函数实例
     * </p>
     */
    private Map<String, IParseFunction> allFunctionMap;

    /**
     * 构造函数
     * <p>
     * 初始化解析函数映射，将所有IParseFunction实例按函数名存储
     * </p>
     *
     * @param parseFunctions 解析函数列表
     */
    public ParseFunctionFactory(List<IParseFunction> parseFunctions) {
        // 如果解析函数列表为空，则直接返回
        if (CollectionUtils.isEmpty(parseFunctions)) {
            return;
        }
        // 初始化函数映射
        allFunctionMap = new HashMap<>();
        // 遍历所有解析函数，按函数名存储
        for (IParseFunction parseFunction : parseFunctions) {
            // 跳过函数名为空的解析函数
            if (StringUtils.isEmpty(parseFunction.functionName())) {
                continue;
            }
            // 存储函数到映射中
            allFunctionMap.put(parseFunction.functionName(), parseFunction);
        }
    }

    /**
     * 根据函数名获取解析函数
     * <p>
     * 从函数映射中查找并返回指定函数名的解析函数
     * </p>
     *
     * @param functionName 函数名
     * @return 解析函数实例，如果不存在则返回null
     */
    public IParseFunction getFunction(String functionName) {
        return allFunctionMap.get(functionName);
    }

    /**
     * 判断指定函数是否为前置函数
     * <p>
     * 前置函数是指在方法执行前需要执行的函数
     * </p>
     *
     * @param functionName 函数名
     * @return 是否为前置函数
     */
    public boolean isBeforeFunction(String functionName) {
        // 获取指定函数名的解析函数
        IParseFunction function = allFunctionMap.get(functionName);
        // 如果函数存在且executeBefore返回true，则为前置函数
        return function != null && function.executeBefore();
    }
}

