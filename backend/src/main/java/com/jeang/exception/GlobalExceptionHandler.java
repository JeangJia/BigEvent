package com.jeang.exception;

import com.jeang.constant.MessageConstant;
import com.jeang.constant.ResultCodeConstant;
import com.jeang.result.Result;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * 全局异常处理
 * <p>
 * 前端约定：HTTP 200 + code != 0 表示业务失败，
 * 所以这里统一返回 Result，不修改 HTTP 状态码（401 除外，留给登录拦截器）。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 参数校验失败，如 @Valid 校验 DTO 不通过
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", msg);
        return Result.fail(ResultCodeConstant.FAIL, msg);
    }

    /**
     * 方法级参数校验失败，如 @RequestParam 上的 @NotBlank / @URL
     * （类上标了 @Validated 时由 Spring 代理抛出）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolation(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", msg);
        return Result.fail(ResultCodeConstant.FAIL, msg);
    }

    /**
     * 缺少必填的 @RequestParam，如缺少 id / articleId
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParameter(MissingServletRequestParameterException e) {
        String name = e.getParameterName();
        log.warn("缺少请求参数: {}", name);
        String msg = switch (name) {
            case "articleId" -> MessageConstant.ARTICLE_ID_EMPTY;
            case "id" -> "id不能为空";
            default -> name + "不能为空";
        };
        return Result.fail(ResultCodeConstant.FAIL, msg);
    }

    /**
     * 请求参数类型不匹配，如 id=abc
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
        String name = e.getName();
        log.warn("请求参数类型不匹配: {}={}", name, e.getValue());
        String msg = "articleId".equals(name)
                ? MessageConstant.ARTICLE_ID_EMPTY
                : "参数" + name + "格式不正确";
        return Result.fail(ResultCodeConstant.FAIL, msg);
    }

    /**
     * 数据完整性约束失败，如外键、唯一索引冲突
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("数据完整性约束失败: {}", e.getMessage());
        return Result.fail(ResultCodeConstant.FAIL, MessageConstant.OPERATION_FAIL);
    }

    /**
     * 请求体格式错误，如 JSON 语法错误、字段类型不匹配
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败: {}", e.getMessage());
        return Result.fail(ResultCodeConstant.FAIL, "请求参数格式错误");
    }

    /**
     * 业务异常，如用户名已被占用
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.fail(ResultCodeConstant.FAIL, e.getMessage());
    }

    /**
     * 唯一键冲突，目前主要是用户名重复注册
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("唯一键冲突: {}", e.getMessage());
        String msg = e.getMessage() != null && e.getMessage().contains("uk_user_username")
                ? MessageConstant.REGISTER_FAIL
                : MessageConstant.OPERATION_FAIL;
        return Result.fail(ResultCodeConstant.FAIL, msg);
    }

    /**
     * 兜底：未预料的异常一律记录堆栈，对外只返回通用提示
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(ResultCodeConstant.FAIL, MessageConstant.OPERATION_FAIL);
    }
}
