package com.jeang.context;

/**
 * 当前登录用户上下文
 * <p>
 * 由 LoginInterceptor 写入，业务层通过 getCurrentId() 取当前用户 id，
 * 请求结束后必须清理，避免线程复用导致串号。
 */
public class BaseContext {

    private static final ThreadLocal<Long> THREAD_LOCAL = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void setCurrentId(Long id) {
        THREAD_LOCAL.set(id);
    }

    public static Long getCurrentId() {
        return THREAD_LOCAL.get();
    }

    public static void removeCurrentId() {
        THREAD_LOCAL.remove();
    }
}
