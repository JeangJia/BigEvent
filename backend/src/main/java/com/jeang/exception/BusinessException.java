package com.jeang.exception;

/**
 * 业务异常
 * <p>
 * 用于表达“规则不允许”的情况，如用户名已被占用，
 * 由 GlobalExceptionHandler 统一转成 Result.fail(msg) 返回给前端。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
