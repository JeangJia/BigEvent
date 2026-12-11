package com.jeang.utils;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

/**
 * 密码加密工具
 * <p>
 * 使用 Spring 自带的 DigestUtils，无需额外依赖。
 * 输出 32 位小写 MD5，与库中已有账号的密码格式保持一致。
 * <p>
 * 注意：MD5 不可逆但没有盐值，仅适合课程/学习项目；
 * 正式项目请改用 BCrypt 等带盐的慢哈希算法。
 */
public class Md5Util {

    /**
     * 工具类，禁止实例化
     */
    private Md5Util() {
    }

    /**
     * 对原始密码加密，得到 32 位小写 MD5
     *
     * @param rawPassword 明文密码
     * @return 32 位小写 MD5
     */
    public static String encrypt(String rawPassword) {
        return DigestUtils.md5DigestAsHex(rawPassword.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 校验明文密码与库中密文是否匹配
     *
     * @param rawPassword     明文密码
     * @param encryptedPassword 库中存储的密文
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encryptedPassword) {
        if (rawPassword == null || encryptedPassword == null) {
            return false;
        }
        return encrypt(rawPassword).equalsIgnoreCase(encryptedPassword);
    }
}
