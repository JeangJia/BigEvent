package com.jeang.config;

import com.jeang.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * Web 配置：注册登录拦截器与放行路径
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    /**
     * 是否对外暴露接口文档，生产环境为 false
     */
    @Value("${app.api-docs.enabled:false}")
    private boolean apiDocsEnabled;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> excludes = new ArrayList<>();
        // 不需要登录态
        excludes.add("/user/login");
        excludes.add("/user/register");
        excludes.add("/comment/list");
        // 文档路径仅在开启时放行，生产环境不暴露
        if (apiDocsEnabled) {
            excludes.add("/doc.html");
            excludes.add("/webjars/**");
            excludes.add("/v3/api-docs/**");
            excludes.add("/swagger-ui/**");
            excludes.add("/swagger-ui.html");
            excludes.add("/favicon.ico");
        }
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludes);
    }
}
