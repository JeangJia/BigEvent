package com.jeang.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * JWT 工具
 * <p>
 * 方法保持 static 方便调用，但配置必须通过 setter 注入：
 * Spring 的 @Value 不支持注入 static 字段，直接标在 static 字段上会一直是 null。
 */
@Slf4j
@Component
public class JwtUtil {

    /**
     * 业务数据存放在这个 claim 下，避免与 exp/iat 等标准字段冲突
     */
    private static final String CLAIMS_KEY = "claims";

    private static String secret;

    private static long expireMinutes;

    @Value("${jwt.secret}")
    public void setSecret(String secret) {
        JwtUtil.secret = secret;
    }

    @Value("${jwt.expire-minutes:720}")
    public void setExpireMinutes(long expireMinutes) {
        JwtUtil.expireMinutes = expireMinutes;
    }

    private static Algorithm algorithm() {
        return Algorithm.HMAC256(secret);
    }

    /**
     * 签发 token
     *
     * @param claims 业务数据，如 userId、username
     * @return 签好名的 token
     */
    public static String genToken(Map<String, Object> claims) {
        long now = System.currentTimeMillis();
        return JWT.create()
                .withClaim(CLAIMS_KEY, claims)
                .withIssuedAt(new Date(now))
                .withExpiresAt(new Date(now + expireMinutes * 60 * 1000))
                .sign(algorithm());
    }

    /**
     * 校验并解析 token，取出签发时放进去的业务数据
     *
     * @param token 客户端传来的 token
     * @return 业务数据
     * @throws com.auth0.jwt.exceptions.JWTVerificationException 签名不合法或已过期
     */
    public static Map<String, Object> parseToken(String token) {
        DecodedJWT jwt = JWT.require(algorithm()).build().verify(token);
        return jwt.getClaim(CLAIMS_KEY).asMap();
    }

    /**
     * 只判断 token 是否有效，不抛异常，适合拦截器里快速分支
     *
     * @param token 客户端传来的 token
     * @return 有效返回 true
     */
    public static boolean isValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            log.debug("token 校验失败: {}", e.getMessage());
            return false;
        }
    }
}
