package com.jeang.result;

import com.jeang.constant.ResultCodeConstant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> success(T data, String msg) {
        return new Result<>(ResultCodeConstant.SUCCESS, msg, data);
    }

    public static Result<Void> success() {
        return new Result<>(ResultCodeConstant.SUCCESS, "success", null);
    }

    public static <T> Result<T> fail(String msg) {
        return new Result<>(ResultCodeConstant.FAIL, msg, null);
    }
}
