package com.xxl.operate.log.support.parse;

import com.xxl.operate.log.service.IFunctionService;
import lombok.AllArgsConstructor;
import org.apache.logging.log4j.util.Strings;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 日志函数解析器
 * <p>
 * 用于解析和执行日志模板中的函数调用
 * 管理函数的缓存和执行结果
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:18
 */
@AllArgsConstructor
public class LogFunctionParser {

    /**
     * 函数服务
     * <p>
     * 用于执行各种日志记录函数
     * </p>
     */
    private IFunctionService functionService;

    /**
     * 获取函数返回值
     * <p>
     * 解析函数调用并获取返回值，如果是方法执行前的函数调用，优先从缓存中获取
     * </p>
     *
     * @param beforeFunctionNameAndReturnMap 方法执行前的函数名和返回值映射
     * @param value                          函数参数值
     * @param expression                     函数表达式
     * @param functionName                   函数名称
     * @return 函数执行结果
     */
    public String getFunctionReturnValue(Map<String, String> beforeFunctionNameAndReturnMap, Object value, String expression, String functionName) {
        // 如果函数名为空，则直接返回参数值
        if (StringUtils.isEmpty(functionName)) {
            return value == null ? Strings.EMPTY : value.toString();
        }

        String functionReturnValue = "";
        // 获取函数调用的唯一标识
        String functionCallInstanceKey = getFunctionCallInstanceKey(functionName, expression);

        // 如果是方法执行前的函数调用且结果已缓存，则从缓存中获取
        if (beforeFunctionNameAndReturnMap != null && beforeFunctionNameAndReturnMap.containsKey(functionCallInstanceKey)) {
            functionReturnValue = beforeFunctionNameAndReturnMap.get(functionCallInstanceKey);
        } else {
            // 否则执行函数并获取返回值
            functionReturnValue = functionService.apply(functionName, value);
        }

        return functionReturnValue;
    }

    /**
     * 获取函数调用的唯一标识
     * <p>
     * 用于缓存函数调用的结果，唯一标识为函数名+参数表达式
     * </p>
     *
     * @param functionName    函数名称
     * @param paramExpression 解析前的表达式
     * @return 函数缓存的key
     */
    public String getFunctionCallInstanceKey(String functionName, String paramExpression) {
        return functionName + paramExpression;
    }

    /**
     * 设置函数服务
     *
     * @param functionService 函数服务
     */
    public void setFunctionService(IFunctionService functionService) {
        this.functionService = functionService;
    }

    /**
     * 检查是否是方法执行前的函数
     * <p>
     * 判断函数是否需要在方法执行前执行
     * </p>
     *
     * @param functionName 函数名称
     * @return 是否是方法执行前的函数
     */
    public boolean beforeFunction(String functionName) {
        return functionService.beforeFunction(functionName);
    }
}
