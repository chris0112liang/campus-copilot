package com.smartcampus.auth.service;

import com.smartcampus.common.util.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Date;

/**
 * 统一Token黑名单服务
 * 
 * <p>合并自 smart-campus-auth 和 smart-campus-auth-center</p>
 * <p>支持两种添加方式：</p>
 * <ul>
 *   <li>add(token) - 自动从JWT中提取过期时间（适用于JWT模式）</li>
 *   <li>add(token, ttl) - 显式指定过期时间（适用于OAuth2模式）</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "auth:blacklist:";
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 添加JWT Token到黑名单（自动提取过期时间）
     * 
     * @param token JWT token
     */
    public void add(String token) {
        if (!StringUtils.hasText(token)) {
            log.warn("Token为空，无法添加到黑名单");
            return;
        }
        
        try {
            Date expiresAt = JwtUtil.getExpirationDate(token);
            if (expiresAt == null) {
                log.warn("无法从Token中提取过期时间");
                return;
            }
            
            long millis = expiresAt.getTime() - System.currentTimeMillis();
            if (millis <= 0) {
                log.debug("Token已过期，无需添加到黑名单");
                return;
            }
            
            stringRedisTemplate.opsForValue().set(buildKey(token), "1", Duration.ofMillis(millis));
            log.debug("Token已添加到黑名单，过期时间: {}ms", millis);
        } catch (Exception e) {
            log.error("添加Token到黑名单失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 添加Token到黑名单（显式指定TTL）
     * 
     * <p>适用于OAuth2 Access Token，因为其格式可能不是JWT</p>
     * 
     * @param token OAuth2 access token
     * @param ttl   有效期
     */
    public void add(String token, Duration ttl) {
        if (!StringUtils.hasText(token)) {
            log.warn("Token为空，无法添加到黑名单");
            return;
        }
        
        if (ttl == null || ttl.isNegative() || ttl.isZero()) {
            log.warn("TTL无效，无法添加到黑名单: {}", ttl);
            return;
        }
        
        stringRedisTemplate.opsForValue().set(buildKey(token), "1", ttl);
        log.debug("Token已添加到黑名单（显式TTL），过期时间: {}s", ttl.getSeconds());
    }

    /**
     * 检查Token是否在黑名单中
     * 
     * @param token 待检查的token
     * @return true-在黑名单中, false-不在黑名单中
     */
    public boolean contains(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        
        Boolean present = stringRedisTemplate.hasKey(buildKey(token));
        boolean result = Boolean.TRUE.equals(present);
        
        if (result) {
            log.debug("Token在黑名单中");
        }
        
        return result;
    }

    /**
     * 从黑名单移除Token（用于测试或特殊场景）
     * 
     * @param token 待移除的token
     * @return true-移除成功, false-token不存在
     */
    public boolean remove(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        
        Boolean removed = stringRedisTemplate.delete(buildKey(token));
        return Boolean.TRUE.equals(removed);
    }

    /**
     * 构建Redis Key
     */
    private String buildKey(String token) {
        return KEY_PREFIX + token;
    }
}