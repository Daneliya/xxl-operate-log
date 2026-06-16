package com.xxl.operate.log.util;

import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * SpEL表达式解析工具
 *
 * @auther xxl
 * @date 2026/1/13 21:49
 */
public class SpelParserUtil {

    /**
     * SpEL解析器
     */
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    /**
     * SpEL模板解析上下文（使用#{ }作为模板分隔符）
     */
    private static final TemplateParserContext TEMPLATE_PARSER_CONTEXT = new TemplateParserContext("#{", "}");

    /**
     * 参数名发现器（获取方法参数名）
     */
    private static final DefaultParameterNameDiscoverer PARAM_NAME_DISCOVERER = new DefaultParameterNameDiscoverer();

    /**
     * 解析SpEL表达式
     *
     * @param spelTemplate SpEL模板（如："修改用户#{user.id}"）
     * @param method       目标方法
     * @param args         方法参数
     * @return 解析后的字符串
     */
    public static String parse(String spelTemplate, Method method, Object[] args) {
        if (spelTemplate == null || spelTemplate.isEmpty()) {
            return "";
        }

        // 1. 获取方法参数名（如：userId, user）
        String[] paramNames = PARAM_NAME_DISCOVERER.getParameterNames(method);
        if (paramNames == null || paramNames.length == 0) {
            return spelTemplate;
        }

        // 2. 构建SpEL上下文（参数名 -> 参数值）
        StandardEvaluationContext context = new StandardEvaluationContext();
        Map<String, Object> paramMap = new HashMap<>();
        for (int i = 0; i < paramNames.length; i++) {
            context.setVariable(paramNames[i], args[i]);
            paramMap.put(paramNames[i], args[i]);
        }

        // 3. 解析SpEL模板（支持普通文本和SpEL表达式混合）
        Expression expression = PARSER.parseExpression(spelTemplate);
//        Expression expression = PARSER.parseExpression(spelTemplate, TEMPLATE_PARSER_CONTEXT);
        return expression.getValue(context, String.class);
    }

    /**
     * 解析方法参数为JSON字符串（用于记录请求参数）
     */
    public static String parseParamsToJson(Method method, Object[] args) {
        String[] paramNames = PARAM_NAME_DISCOVERER.getParameterNames(method);
        if (paramNames == null || paramNames.length == 0) {
            return "{}";
        }
        Map<String, Object> paramMap = new HashMap<>();
        for (int i = 0; i < paramNames.length; i++) {
            paramMap.put(paramNames[i], args[i]);
        }
        return com.alibaba.fastjson.JSON.toJSONString(paramMap);
    }
}
