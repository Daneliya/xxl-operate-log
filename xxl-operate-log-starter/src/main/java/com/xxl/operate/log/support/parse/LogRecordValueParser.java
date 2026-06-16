package com.xxl.operate.log.support.parse;

import com.xxl.operate.log.beans.MethodExecuteResult;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.expression.EvaluationContext;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日志记录值解析器
 * <p>
 * 用于解析日志模板中的SpEL表达式和函数调用，将模板转换为最终的日志内容
 * </p>
 *
 * @author xxl
 * @date 2026/1/15 11:13
 */
public class LogRecordValueParser implements BeanFactoryAware {

    /**
     * 日志模板正则表达式
     * <p>
     * 用于匹配日志模板中的表达式，格式为：{functionName{expression}}
     * </p>
     */
    private static final Pattern pattern = Pattern.compile("\\{\\s*(\\w*)\\s*\\{(.*?)}}");

    /**
     * 逗号常量
     * <p>
     * 用于解析函数参数列表
     * </p>
     */
    public static final String COMMA = ",";

    /**
     * 表达式评估器
     * <p>
     * 用于解析和评估SpEL表达式
     * </p>
     */
    private final LogRecordExpressionEvaluator expressionEvaluator = new LogRecordExpressionEvaluator();

    /**
     * Spring Bean工厂
     * <p>
     * 用于获取Spring容器中的Bean
     * </p>
     */
    protected BeanFactory beanFactory;

    /**
     * 差异相同是否保存日志
     * <p>
     * 配置当对象差异相同时是否保存日志
     * </p>
     */
    protected boolean diffSameWhetherSaveLog;

    /**
     * 日志函数解析器
     * <p>
     * 用于解析和执行日志模板中的函数调用
     * </p>
     */
    private LogFunctionParser logFunctionParser;

    /**
     * 差异解析函数
     * <p>
     * 用于计算和比较对象之间的差异
     * </p>
     */
//    private DiffParseFunction diffParseFunction;

    /**
     * 计算字符串中指定子串出现的次数
     * <p>
     * 用于解析函数参数列表
     * </p>
     *
     * @param srcText  源字符串
     * @param findText 要查找的子串
     * @return 出现次数
     */
    public static int strCount(String srcText, String findText) {
        int count = 0;
        int index = 0;
        while ((index = srcText.indexOf(findText, index)) != -1) {
            index = index + findText.length();
            count++;
        }
        return count;
    }

    /**
     * 处理单个日志模板
     * <p>
     * 解析单个日志模板中的SpEL表达式和函数调用
     * </p>
     *
     * @param methodExecuteResult            方法执行结果
     * @param templates                      日志模板
     * @param beforeFunctionNameAndReturnMap 前置函数返回值映射
     * @return 解析后的日志内容
     */
    public String singleProcessTemplate(MethodExecuteResult methodExecuteResult,
                                        String templates,
                                        Map<String, String> beforeFunctionNameAndReturnMap) {
        // 调用processTemplate方法处理单个模板
        Map<String, String> stringStringMap = processTemplate(Collections.singletonList(templates), methodExecuteResult,
                beforeFunctionNameAndReturnMap);
        // 返回解析后的结果
        return stringStringMap.get(templates);
    }

    /**
     * 处理多个日志模板
     * <p>
     * 解析多个日志模板中的SpEL表达式和函数调用
     * </p>
     *
     * @param templates                      日志模板集合
     * @param methodExecuteResult            方法执行结果
     * @param beforeFunctionNameAndReturnMap 前置函数返回值映射
     * @return 解析后的日志内容映射
     */
    public Map<String, String> processTemplate(Collection<String> templates,
                                               MethodExecuteResult methodExecuteResult,
                                               Map<String, String> beforeFunctionNameAndReturnMap) {
        Map<String, String> expressionValues = new HashMap<>();

        // 创建表达式评估上下文
        EvaluationContext evaluationContext = expressionEvaluator.createEvaluationContext(methodExecuteResult.getMethod(),
                methodExecuteResult.getArgs(), methodExecuteResult.getTargetClass(), methodExecuteResult.getResult(),
                methodExecuteResult.getErrorMsg(), beanFactory);

        // 遍历所有日志模板
        for (String expressionTemplate : templates) {
            // 检查模板中是否包含表达式
            if (expressionTemplate.contains("{")) {
                // 创建匹配器
                Matcher matcher = pattern.matcher(expressionTemplate);
                StringBuffer parsedStr = new StringBuffer();
                // 创建注解元素键
                AnnotatedElementKey annotatedElementKey = new AnnotatedElementKey(methodExecuteResult.getMethod(), methodExecuteResult.getTargetClass());
                boolean sameDiff = false;

                // 遍历所有匹配的表达式
                while (matcher.find()) {
                    // 获取表达式内容
                    String expression = matcher.group(2);
                    // 获取函数名
                    String functionName = matcher.group(1);

                    // 处理差异函数
//                    if (DiffParseFunction.diffFunctionName.equals(functionName)) {
//                        // 获取差异函数值
//                        expression = getDiffFunctionValue(evaluationContext, annotatedElementKey, expression);
//                        // 检查差异是否相同
//                        sameDiff = Objects.equals("", expression);
//                    } else {
                    // 评估SpEL表达式
                    Object value = expressionEvaluator.parseExpression(expression, annotatedElementKey, evaluationContext);
                    // 执行函数调用并获取返回值
                    expression = logFunctionParser.getFunctionReturnValue(beforeFunctionNameAndReturnMap, value, expression, functionName);
//                    }

                    // 替换匹配的表达式
                    matcher.appendReplacement(parsedStr, Matcher.quoteReplacement(expression == null ? "" : expression));
                }

                // 追加剩余内容
                matcher.appendTail(parsedStr);

                // 检查是否需要记录相同差异的日志
                expressionValues.put(expressionTemplate, recordSameDiff(sameDiff, diffSameWhetherSaveLog) ? parsedStr.toString() : expressionTemplate);
            } else {
                // 如果模板中不包含表达式，则直接返回
                expressionValues.put(expressionTemplate, expressionTemplate);
            }
        }

        return expressionValues;
    }

    /**
     * 判断是否记录相同差异的日志
     * <p>
     * 根据配置和差异情况决定是否记录日志
     * </p>
     *
     * @param sameDiff               差异是否相同
     * @param diffSameWhetherSaveLog 差异相同是否保存日志的配置
     * @return 是否记录日志
     */
    private boolean recordSameDiff(boolean sameDiff, boolean diffSameWhetherSaveLog) {
        if (diffSameWhetherSaveLog == true) {
            // 如果配置为差异相同也保存日志，则返回true
            return true;
        }
        if (!diffSameWhetherSaveLog && sameDiff) {
            // 如果配置为差异相同不保存日志且差异相同，则返回false
            return false;
        }
        // 其他情况返回true
        return true;
    }

    /**
     * 获取差异函数的值
     * <p>
     * 解析差异函数参数并执行差异计算
     * </p>
     *
     * @param evaluationContext   表达式评估上下文
     * @param annotatedElementKey 注解元素键
     * @param expression          差异函数表达式
     * @return 差异结果
     */
//    private String getDiffFunctionValue(EvaluationContext evaluationContext, AnnotatedElementKey annotatedElementKey, String expression) {
//        // 解析差异函数参数
//        String[] params = parseDiffFunction(expression);
//
//        // 处理单个参数的情况
//        if (params.length == 1) {
//            // 评估目标对象表达式
//            Object targetObj = expressionEvaluator.parseExpression(params[0], annotatedElementKey, evaluationContext);
//            // 计算对象差异
//            expression = diffParseFunction.diff(targetObj);
//        }
//        // 处理两个参数的情况
//        else if (params.length == 2) {
//            // 评估源对象表达式
//            Object sourceObj = expressionEvaluator.parseExpression(params[0], annotatedElementKey, evaluationContext);
//            // 评估目标对象表达式
//            Object targetObj = expressionEvaluator.parseExpression(params[1], annotatedElementKey, evaluationContext);
//            // 计算两个对象之间的差异
//            expression = diffParseFunction.diff(sourceObj, targetObj);
//        }
//
//        return expression;
//    }

    /**
     * 解析差异函数参数
     * <p>
     * 将差异函数表达式解析为参数数组
     * </p>
     *
     * @param expression 差异函数表达式
     * @return 参数数组
     */
    private String[] parseDiffFunction(String expression) {
        // 如果表达式包含且仅包含一个逗号，则按逗号分割参数
        if (expression.contains(COMMA) && strCount(expression, COMMA) == 1) {
            return expression.split(COMMA);
        }
        // 否则将整个表达式作为单个参数
        return new String[]{expression};
    }

    /**
     * 处理前置执行函数模板
     * <p>
     * 解析日志模板中的前置函数调用并执行
     * </p>
     *
     * @param templates   日志模板集合
     * @param targetClass 目标类
     * @param method      目标方法
     * @param args        方法参数
     * @return 前置函数返回值映射
     */
    public Map<String, String> processBeforeExecuteFunctionTemplate(Collection<String> templates, Class<?> targetClass, Method method, Object[] args) {
        Map<String, String> functionNameAndReturnValueMap = new HashMap<>();

        // 创建表达式评估上下文
        EvaluationContext evaluationContext = expressionEvaluator.createEvaluationContext(method, args, targetClass, null, null, beanFactory);

        // 遍历所有日志模板
        for (String expressionTemplate : templates) {
            // 检查模板中是否包含表达式
            if (expressionTemplate.contains("{")) {
                // 创建匹配器
                Matcher matcher = pattern.matcher(expressionTemplate);

                // 遍历所有匹配的表达式
                while (matcher.find()) {
                    // 获取表达式内容
                    String expression = matcher.group(2);

                    // 跳过包含#_ret或#_errorMsg的表达式（这些是方法执行结果相关的，前置执行时还不可用）
                    if (expression.contains("#_ret") || expression.contains("#_errorMsg")) {
                        continue;
                    }

                    // 创建注解元素键
                    AnnotatedElementKey annotatedElementKey = new AnnotatedElementKey(method, targetClass);
                    // 获取函数名
                    String functionName = matcher.group(1);

                    // 检查是否为前置函数
                    if (logFunctionParser.beforeFunction(functionName)) {
                        // 评估SpEL表达式
                        Object value = expressionEvaluator.parseExpression(expression, annotatedElementKey, evaluationContext);
                        // 执行函数调用并获取返回值
                        String functionReturnValue = logFunctionParser.getFunctionReturnValue(null, value, expression, functionName);
                        // 获取函数调用实例键
                        String functionCallInstanceKey = logFunctionParser.getFunctionCallInstanceKey(functionName, expression);
                        // 保存函数返回值
                        functionNameAndReturnValueMap.put(functionCallInstanceKey, functionReturnValue);
                    }
                }
            }
        }

        return functionNameAndReturnValueMap;
    }

    /**
     * 设置Bean工厂
     * <p>
     * 实现BeanFactoryAware接口的方法，用于获取Spring Bean工厂
     * </p>
     *
     * @param beanFactory Spring Bean工厂
     * @throws BeansException Bean异常
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    /**
     * 设置日志函数解析器
     * <p>
     * 用于依赖注入LogFunctionParser实例
     * </p>
     *
     * @param logFunctionParser 日志函数解析器
     */
    public void setLogFunctionParser(LogFunctionParser logFunctionParser) {
        this.logFunctionParser = logFunctionParser;
    }

    /**
     * 设置差异解析函数
     * <p>
     * 用于依赖注入DiffParseFunction实例
     * </p>
     *
     * @param diffParseFunction 差异解析函数
     */
//    public void setDiffParseFunction(DiffParseFunction diffParseFunction) {
//        this.diffParseFunction = diffParseFunction;
//    }
}

