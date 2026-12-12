package com.jeang.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.jeang.constant.MessageConstant;
import com.jeang.constant.ResultCodeConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应体
 * <p>
 * ALWAYS 保证即使 data 为 null，序列化后也一定包含 code、msg、data 三个字段，
 * 不受全局 jackson 配置影响。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class Result<T> {
    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        return new Result<>(ResultCodeConstant.SUCCESS, MessageConstant.OPERATION_SUCCESS, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCodeConstant.SUCCESS, MessageConstant.OPERATION_SUCCESS, data);
    }

    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(ResultCodeConstant.SUCCESS, msg, data);
    }

    /**
     * 只返回成功提示、不带数据的场景（如注册、注销）
     * 单独命名而不叫 success(String)，避免与 success(T data) 在 T 为 String 时产生歧义
     */
    public static <T> Result<T> successMsg(String msg) {
        return new Result<>(ResultCodeConstant.SUCCESS, msg, null);
    }

    public static <T> Result<T> fail(String msg) {
        return new Result<>(ResultCodeConstant.FAIL, msg, null);
    }

    public static <T> Result<T> fail(int code, String msg) {
        return new Result<>(code, msg, null);
    }

}
