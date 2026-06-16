package com.xxl.operate.log.support.parse;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.context.expression.CachedExpressionEvaluator;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 日志记录表达式评估器
 * <p>
 * 用于解析和评估日志模板中的SpEL表达式
 * 继承自Spring的CachedExpressionEvaluator，实现表达式的缓存机制以提高性能
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:14
 */
public class LogRecordExpressionEvaluator extends CachedExpressionEvaluator {

    /**
     * 目标方法缓存
     * <p>
     * 缓存方法和目标类的对应关系，提高方法查找效率
     * </p>
     */
    private final Map<AnnotatedElementKey, Method> targetMethodCache = new ConcurrentHashMap<>(64);

    /**
     * 表达式缓存
     * <p>
     * 缓存解析后的SpEL表达式，避免重复解析，提高性能
     * </p>
     */
    private final Map<ExpressionKey, Expression> expressionCache = new ConcurrentHashMap<>(64);

    /**
     * 解析并评估SpEL表达式
     * <p>
     * 从缓存中获取或解析SpEL表达式，然后在指定的评估上下文中评估表达式
     * </p>
     *
     * @param conditionExpression SpEL表达式字符串
     * @param methodKey           方法键
     * @param evalContext         评估上下文
     * @return 表达式评估结果
     */
    public Object parseExpression(String conditionExpression, AnnotatedElementKey methodKey, EvaluationContext evalContext) {
        // 从缓存中获取或解析表达式，然后评估表达式
        return getExpression(this.expressionCache, methodKey, conditionExpression).getValue(evalContext, Object.class);
    }

    /**
     * 创建表达式评估上下文
     * <p>
     * 创建用于评估SpEL表达式的上下文，包含方法参数、返回值、错误信息等
     * </p>
     *
     * @param method      目标方法
     * @param args        方法参数
     * @param targetClass 目标类
     * @param result      方法返回值（可能为null）
     * @param errorMsg    错误信息
     * @param beanFactory Spring Bean工厂
     * @return 表达式评估上下文
     */
    public EvaluationContext createEvaluationContext(Method method, Object[] args, Class<?> targetClass,
                                                     Object result, String errorMsg, BeanFactory beanFactory) {
        // 获取目标方法
        Method targetMethod = getTargetMethod(targetClass, method);

        // 创建日志记录评估上下文
        LogRecordEvaluationContext evaluationContext = new LogRecordEvaluationContext(
                null, targetMethod, args, getParameterNameDiscoverer(), result, errorMsg);

        // 如果提供了Bean工厂，则设置Bean解析器
        if (beanFactory != null) {
            evaluationContext.setBeanResolver(new BeanFactoryResolver(beanFactory));
        }

        return evaluationContext;
    }

    /**
     * 获取目标方法
     * <p>
     * 从缓存中获取或计算目标方法，考虑AOP代理的情况
     * </p>
     *
     * @param targetClass 目标类
     * @param method      方法
     * @return 目标方法
     */
    private Method getTargetMethod(Class<?> targetClass, Method method) {
        // 创建方法键
        AnnotatedElementKey methodKey = new AnnotatedElementKey(method, targetClass);

        // 从缓存中获取或计算目标方法
        return targetMethodCache.computeIfAbsent(methodKey, k -> AopUtils.getMostSpecificMethod(method, targetClass));
    }
}
