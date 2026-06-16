package com.xxl.operate.log.util;

import lombok.Data;

/**
 * 操作人上下文
 *
 * @auther xxl
 * @date 2026/1/13 21:49
 */
public class UserContextHolder {

    private static final ThreadLocal<UserInfo> USER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setUser(UserInfo userInfo) {
        USER_THREAD_LOCAL.set(userInfo);
    }

    /**
     * 获取当前用户
     */
    public static UserInfo getUser() {
        return USER_THREAD_LOCAL.get();
    }

    /**
     * 清除上下文
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }

    @Data
    public static class UserInfo {
        private Integer tenantId;
        private Integer userId;
        private String userName;
    }
}
