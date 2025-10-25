package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.SessionConcurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 会话并发控制服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 基于Redis实现会话并发控制，防止账号共享
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SessionConcurrencyServiceImpl implements SessionConcurrencyService {

    private final StringRedisTemplate redisTemplate;

    private static final String SESSION_KEY_PREFIX = "session:user:";
    private static final Duration SESSION_TTL = Duration.ofDays(7); // 会话过期时间：7天

    @Value("${auth.session.max-concurrent:2}")
    private int maxConcurrentSessions;

    @Override
    public String registerSession(Long userId, String token) {
        String sessionKey = getSessionKey(userId);
        String kickedToken = null;

        // 获取当前所有会话（按分数排序，分数为时间戳）
        Set<String> sessions = redisTemplate.opsForZSet().range(sessionKey, 0, -1);
        
        if (sessions != null && sessions.size() >= maxConcurrentSessions) {
            // 超过最大并发数，踢出最早的会话
            Set<String> oldestSessions = redisTemplate.opsForZSet().range(sessionKey, 0, 0);
            if (oldestSessions != null && !oldestSessions.isEmpty()) {
                kickedToken = oldestSessions.iterator().next();
                redisTemplate.opsForZSet().remove(sessionKey, kickedToken);
                log.info("用户[{}]会话超过最大并发数[{}]，踢出旧会话: {}", userId, maxConcurrentSessions, kickedToken);
            }
        }

        // 注册新会话，使用当前时间戳作为分数
        long timestamp = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(sessionKey, token, timestamp);
        
        // 设置过期时间
        redisTemplate.expire(sessionKey, SESSION_TTL);
        
        log.debug("注册会话: userId={}, token={}", userId, token);
        return kickedToken;
    }

    @Override
    public boolean isSessionValid(Long userId, String token) {
        String sessionKey = getSessionKey(userId);
        Double score = redisTemplate.opsForZSet().score(sessionKey, token);
        boolean valid = score != null;
        
        if (!valid) {
            log.debug("会话无效: userId={}, token={}", userId, token);
        }
        
        return valid;
    }

    @Override
    public void revokeSession(Long userId, String token) {
        String sessionKey = getSessionKey(userId);
        Long removed = redisTemplate.opsForZSet().remove(sessionKey, token);
        
        if (removed != null && removed > 0) {
            log.info("撤销会话: userId={}, token={}", userId, token);
        }
    }

    @Override
    public void revokeAllSessions(Long userId) {
        String sessionKey = getSessionKey(userId);
        Boolean deleted = redisTemplate.delete(sessionKey);
        
        if (Boolean.TRUE.equals(deleted)) {
            log.info("撤销用户所有会话: userId={}", userId);
        }
    }

    @Override
    public List<String> getUserSessions(Long userId) {
        String sessionKey = getSessionKey(userId);
        Set<String> sessions = redisTemplate.opsForZSet().range(sessionKey, 0, -1);
        
        if (sessions == null) {
            return new ArrayList<>();
        }
        
        return new ArrayList<>(sessions);
    }

    @Override
    public int getActiveSessionCount(Long userId) {
        String sessionKey = getSessionKey(userId);
        Long count = redisTemplate.opsForZSet().size(sessionKey);
        return count != null ? count.intValue() : 0;
    }

    @Override
    public int getMaxConcurrentSessions() {
        return maxConcurrentSessions;
    }

    private String getSessionKey(Long userId) {
        return SESSION_KEY_PREFIX + userId;
    }
}
