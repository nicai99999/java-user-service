package com.chaoyi.test_w2_9_20.utils;

import java.util.Map;

/**
 * ThreadLocal 工具类
 * <p>
 * 用于在当前请求线程中存取用户信息。
 * 拦截器验证 token 后把用户信息存入，Controller 和 Service 通过 get() 取出。
 * 请求结束后必须调用 remove() 清理，防止内存泄漏。
 * </p>
 */
public class ThreadLocalUtil {

    /** 存储当前线程的用户信息 */
    private static final ThreadLocal<Map<String, Object>> THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 获取当前线程的用户信息
     *
     * @return 用户信息 Map，如果未设置则返回 null
     */
    public static Map<String, Object> get() {
        return THREAD_LOCAL.get();
    }

    /**
     * 存储用户信息到当前线程
     *
     * @param value 用户信息 Map
     */
    public static void set(Map<String, Object> value) {
        THREAD_LOCAL.set(value);
    }

    /**
     * 清除当前线程的用户信息
     * 必须在请求结束后调用，防止内存泄漏
     */
    public static void remove() {
        THREAD_LOCAL.remove();
    }
}
