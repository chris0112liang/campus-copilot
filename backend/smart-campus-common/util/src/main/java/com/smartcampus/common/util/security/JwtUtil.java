package com.smartcampus.common.util.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * JWT 工具类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供 JWT Token 的生成、解析、验证功能，用于实现无状态的用户认证
 */
@Slf4j
public class JwtUtil {

    /**
     * JWT 密钥（实际使用时应从配置文件读取）
     * 注意：密钥长度必须 >= 256 位（32字节）
     */
    private static final String SECRET_KEY = "smart-campus-jwt-secret-key-2025-very-long-string-for-security";

    /**
     * Token 过期时间（单位：毫秒）- 默认 7 天
     */
    private static final long DEFAULT_EXPIRATION = 7 * 24 * 60 * 60 * 1000L;

    /**
     * 生成密钥对象
     *
     * @return SecretKey 密钥对象
     */
    private static SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT Token
     *
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT Token 字符串
     */
    public static String generateToken(Long userId, String username) {
        return generateToken(userId, username, DEFAULT_EXPIRATION);
    }

    public static String generateToken(Long userId, String username, long ttlMillis) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + resolveTtl(ttlMillis));

        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .claim("username", username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 生成 JWT Token（支持自定义声明）
     *
     * @param claims 自定义声明
     * @return JWT Token 字符串
     */
    public static String generateToken(Map<String, Object> claims) {
        return generateToken(claims, DEFAULT_EXPIRATION);
    }

    public static String generateToken(Map<String, Object> claims, long ttlMillis) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + resolveTtl(ttlMillis));

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSecretKey())
                .compact();
    }

    /**
     * 解析 JWT Token
     *
     * @param token JWT Token 字符串
     * @return Claims 声明对象，包含 Token 中的所有信息
     * @throws io.jsonwebtoken.JwtException 当 Token 无效或已过期时抛出
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 Token 中获取用户ID
     *
     * @param token JWT Token 字符串
     * @return 用户ID，Token 无效时返回 null
     */
    public static Long getUserId(String token) {
        try {
            Claims claims = parseToken(token);
            Object userId = claims.get("userId");
            if (userId instanceof Integer) {
                return ((Integer) userId).longValue();
            }
            return (Long) userId;
        } catch (Exception e) {
            log.error("解析 Token 失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token JWT Token 字符串
     * @return 用户名，Token 无效时返回 null
     */
    public static String getUsername(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("解析 Token 失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中获取过期时间
     *
     * @param token JWT Token 字符串
     * @return 过期时间，Token 无效时返回 null
     */
    public static Date getExpirationDate(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("解析 Token 失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token JWT Token 字符串
     * @return 有效返回 true，无效或已过期返回 false
     */
    public static boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            log.warn("Token 验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 判断 Token 是否已过期
     *
     * @param token JWT Token 字符串
     * @return 已过期返回 true，未过期或 Token 无效返回 false
     */
    public static boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    private static long resolveTtl(long ttlMillis) {
        if (ttlMillis <= 0) {
            return DEFAULT_EXPIRATION;
        }
        return ttlMillis;
    }
}
