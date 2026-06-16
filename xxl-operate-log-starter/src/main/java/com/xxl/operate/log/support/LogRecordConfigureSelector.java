package com.xxl.operate.log.support;

import org.springframework.context.annotation.AdviceMode;
import org.springframework.lang.Nullable;

/**
 * @author xxl
 * @date 2026/1/14 09:23
 */
public class LogRecordConfigureSelector {

    private static final String ASYNC_EXECUTION_ASPECT_CONFIGURATION_CLASS_NAME = "com.xxl.operate.log.config.LogRecordProxyAutoConfiguration";

    @Nullable
    public String[] selectImports(AdviceMode adviceMode) {
        switch (adviceMode) {
            case PROXY:
//                return new String[] { LogRecordProxyAutoConfiguration.class.getName() };
            case ASPECTJ:
                return new String[] { "com.xxl.operate.log.starter.configuration.LogRecordProxyAutoConfiguration" };
        }
        return null;
    }

}
