package com.jeang.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jeang.constant.MessageConstant;
import com.jeang.context.BaseContext;
import com.jeang.result.Result;
import com.jeang.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 登录拦截器
 * <p>
 * 从 token 头取 token，校验通过后把 userId 写入 BaseContext，
 * 失败返回 401（前端据此清理 token 并跳登录页）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    /**
     * 存放 token 的请求头名，与前端 request.ts 中的写法保持一致
     */
    private static final String TOKEN_HEADER = "token";

    /**
     * 兼容用标准 Authorization 头的调用方，token 头优先
     */
    private static final String FALLBACK_TOKEN_HEADER = "Authorization";

    private static final String BEARER_PREFIX = "Bearer ";

    /**
     * JWT 中存放业务数据的 claim 名，与 JwtUtil 保持一致
     */
    private static final String CLAIM_USER_ID = "userId";

    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 静态资源、404 等非 Controller 请求直接放行，不返回 401
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = resolveToken(request);
        if (token == null) {
            reject(request, response, "请求未携带 token");
            return false;
        }

        try {
            Map<String, Object> claims = JwtUtil.parseToken(token);
            Object userId = claims.get(CLAIM_USER_ID);
            if (userId instanceof Number number) {
                BaseContext.setCurrentId(number.longValue());
            }
            return true;
        } catch (Exception e) {
            reject(request, response, e.getMessage());
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 线程复用，务必清理，否则下一个请求可能拿到上一个用户
        BaseContext.removeCurrentId();
    }

    /**
     * 取 token：优先 token 头，其次兼容 Authorization 头；
     * 两种头都允许直接塞 token 或带 "Bearer " 前缀。
     */
    private String resolveToken(HttpServletRequest request) {
        String token = request.getHeader(TOKEN_HEADER);
        if (token == null || token.isBlank()) {
            token = request.getHeader(FALLBACK_TOKEN_HEADER);
        }
        if (token == null || token.isBlank()) {
            return null;
        }
        return token.startsWith(BEARER_PREFIX)
                ? token.substring(BEARER_PREFIX.length()).trim()
                : token;
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String reason) throws IOException {
        log.warn("拦截未登录请求: {} {}, 原因: {}", request.getMethod(), request.getRequestURI(), reason);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), Result.fail(MessageConstant.NOT_LOGIN));
    }
}
