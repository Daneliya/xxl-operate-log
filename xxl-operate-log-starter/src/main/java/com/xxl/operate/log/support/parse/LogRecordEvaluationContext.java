package com.xxl.operate.log.support.parse;

import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.ParameterNameDiscoverer;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 日志记录评估上下文
 * <p>
 * 用于在评估SpEL表达式时提供上下文信息，扩展了Spring的MethodBasedEvaluationContext
 * 添加了日志记录特有的变量和上下文
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:15
 */
public class LogRecordEvaluationContext extends MethodBasedEvaluationContext {

    /**
     * 构造函数
     * <p>
     * 创建日志记录评估上下文，设置方法参数、返回值、错误信息等变量
     * </p>
     *
     * @param rootObject              根对象
     * @param method                  目标方法
     * @param arguments               方法参数
     * @param parameterNameDiscoverer 参数名发现器
     * @param ret                     方法返回值
     * @param errorMsg                错误信息
     */
    public LogRecordEvaluationContext(Object rootObject, Method method, Object[] arguments,
                                      ParameterNameDiscoverer parameterNameDiscoverer, Object ret, String errorMsg) {
        // 调用父类构造函数
        super(rootObject, method, arguments, parameterNameDiscoverer);

        // 获取当前方法的上下文变量
        Map<String, Object> variables = LogRecordContext.getVariables();
        // 获取全局变量
        Map<String, Object> globalVariable = LogRecordContext.getGlobalVariableMap();

        // 设置当前方法的上下文变量
        if (variables != null) {
            setVariables(variables);
        }

        // 设置全局变量（如果变量不存在）
        if (globalVariable != null && !globalVariable.isEmpty()) {
            for (Map.Entry<String, Object> entry : globalVariable.entrySet()) {
                // 只有当变量不存在时才设置
                if (lookupVariable(entry.getKey()) == null) {
                    setVariable(entry.getKey(), entry.getValue());
                }
            }
        }

        // 设置方法返回值变量
        setVariable("_ret", ret);
        // 设置错误信息变量
        setVariable("_errorMsg", errorMsg);
    }
}