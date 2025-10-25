package com.smartcampus.common.util.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供密码的加密和验证功能，使用 Spring Security 的 BCryptPasswordEncoder 确保密码安全存储
 */
public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 加密密码
     *
     * @param rawPassword 原始密码（明文）
     * @return 加密后的密码哈希值
     */
    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    /**
     * 验证密码
     *
     * @param rawPassword 原始密码（明文）
     * @param encodedPassword 加密后的密码哈希值
     * @return 密码匹配返回 true，不匹配返回 false
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return encoder.matches(rawPassword, encodedPassword);
    }
}
