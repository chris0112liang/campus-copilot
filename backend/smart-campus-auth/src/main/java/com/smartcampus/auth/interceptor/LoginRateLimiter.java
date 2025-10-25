package com.smartcampus.auth.interceptor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 登录限流器 - 防止暴力破解攻击
 *
 * 功能说明:
 * 1. 记录登录失败次数
 * 2. 超过5次失败自动锁定5分钟
 * 3. 登录成功清除失败记录
 * 4. 支持IP和用户名双重限流
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginRateLimiter {

    private final RedisTemplate<String, Object> redisTemplate;

    /** 最大尝试次数 */
    private static final int MAX_ATTEMPTS = 5;
    /** 锁定时间（秒） */
    private static final int LOCK_TIME = 300;
    /** 告警阈值 */
    private static final int ALERT_THRESHOLD = 3;
    /** IP限流倍数 */
    private static final int IP_ATTEMPTS_MULTIPLIER = 2;
    /** IP锁定时间倍数 */
    private static final int IP_LOCK_TIME_MULTIPLIER = 2;

    /**
     * 检查是否被限流锁定
     *
     * @param username 用户名
     * @param ip       IP地址
     * @return true-被锁定, false-未锁定
     */
    public boolean isBlocked(String username, String ip) {
        if (username == null || ip == null) {
            return false;
        }
        // 检查用户名是否被锁定
        String userKey = buildUserKey(username);
        Integer userAttempts = (Integer) redisTemplate.opsForValue().get(userKey);
        if (userAttempts != null && userAttempts >= MAX_ATTEMPTS) {
            log.warn("用户[{}]登录失败次数过多，已被锁定", username);
            return true;
        }

        // 检查IP是否被锁定
        String ipKey = buildIpKey(ip);
        Integer ipAttempts = (Integer) redisTemplate.opsForValue().get(ipKey);
        if (ipAttempts != null && ipAttempts >= MAX_ATTEMPTS * IP_ATTEMPTS_MULTIPLIER) {  // IP限制更严格
            log.warn("IP[{}]登录失败次数过多，已被锁定", ip);
            return true;
        }

        return false;
    }

    /**
     * 记录登录失败
     *
     * @param username 用户名
     * @param ip       IP地址
     */
    public void recordFailedAttempt(String username, String ip) {
        if (username == null || ip == null) {
            return;
        }
        // 记录用户失败次数
        String userKey = buildUserKey(username);
        Long userAttempts = redisTemplate.opsForValue().increment(userKey);
        redisTemplate.expire(userKey, LOCK_TIME, TimeUnit.SECONDS);

        // 记录IP失败次数
        String ipKey = buildIpKey(ip);
        Long ipAttempts = redisTemplate.opsForValue().increment(ipKey);
        redisTemplate.expire(ipKey, LOCK_TIME * IP_LOCK_TIME_MULTIPLIER, TimeUnit.SECONDS);  // IP锁定时间更长

        log.info("登录失败记录 - 用户[{}]失败{}次, IP[{}]失败{}次",
            username, userAttempts, ip, ipAttempts);

        // 发送告警
        if (userAttempts != null && userAttempts == ALERT_THRESHOLD) {
            sendAlert(username, ip, "用户连续登录失败" + ALERT_THRESHOLD + "次");
        }

        if (ipAttempts != null && ipAttempts == MAX_ATTEMPTS) {
            sendAlert(username, ip, "IP连续登录失败" + MAX_ATTEMPTS + "次，可能存在暴力破解");
        }
    }

    /**
     * 清除失败记录（登录成功时调用）
     *
     * @param username 用户名
     * @param ip       IP地址
     */
    public void clearFailedAttempts(String username, String ip) {
        if (username == null || ip == null) {
            return;
        }
        String userKey = buildUserKey(username);
        String ipKey = buildIpKey(ip);

        redisTemplate.delete(userKey);
        redisTemplate.delete(ipKey);

        log.info("清除登录失败记录 - 用户[{}], IP[{}]", username, ip);
    }

    /**
     * 获取剩余尝试次数
     *
     * @param username 用户名
     * @return 剩余次数，如果username为null返回最大尝试次数
     */
    public int getRemainingAttempts(String username) {
        if (username == null) {
            return MAX_ATTEMPTS;
        }
        String userKey = buildUserKey(username);
        Integer attempts = (Integer) redisTemplate.opsForValue().get(userKey);
        if (attempts == null) {
            return MAX_ATTEMPTS;
        }
        return Math.max(0, MAX_ATTEMPTS - attempts);
    }

    /**
     * 获取锁定剩余时间（秒）
     *
     * @param username 用户名
     * @return 剩余时间（秒），未锁定或username为null时返回0
     */
    public long getLockRemainingTime(String username) {
        if (username == null) {
            return 0;
        }
        String userKey = buildUserKey(username);
        Long ttl = redisTemplate.getExpire(userKey, TimeUnit.SECONDS);
        return ttl != null ? ttl : 0;
    }

    /**
     * 发送安全告警
     * 
     * @param username 用户名
     * @param ip IP地址
     * @param message 告警消息
     */
    private void sendAlert(String username, String ip, String message) {
        // 记录安全告警日志
        log.error("【安全告警】{} - 用户:{}, IP:{}", message, username, ip);

        // 后续可接入告警系统（邮件/短信/钉钉）
        // notificationService.sendSecurityAlert(username, ip, message);
    }

    /**
     * 构建用户限流Key
     *
     * @param username 用户名
     * @return Redis键
     */
    private String buildUserKey(String username) {
        return "login:failed:user:" + username;
    }

    /**
     * 构建IP限流Key
     *
     * @param ip IP地址
     * @return Redis键
     */
    private String buildIpKey(String ip) {
        return "login:failed:ip:" + ip;
    }

    /**
     * 检查IP是否在黑名单中
     *
     * @param ip IP地址
     * @return true-在黑名单中
     */
    public boolean isIpBlacklisted(String ip) {
        String blacklistKey = "security:blacklist:ip:" + ip;
        return Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey));
    }

    /**
     * 添加IP到黑名单
     *
     * @param ip     IP地址
     * @param reason 原因
     * @param hours  封禁小时数
     */
    public void addIpToBlacklist(String ip, String reason, int hours) {
        String blacklistKey = "security:blacklist:ip:" + ip;
        redisTemplate.opsForValue().set(blacklistKey, reason);
        redisTemplate.expire(blacklistKey, hours, TimeUnit.HOURS);

        log.error("IP[{}]已加入黑名单，原因：{}，封禁{}小时", ip, reason, hours);
        sendAlert("SYSTEM", ip, "IP已加入黑名单：" + reason);
    }
}