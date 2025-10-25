package com.smartcampus.common.infrastructure.lock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Redis分布式锁实现类
 *
 * <p>使用SET NX EX命令 + Lua脚本实现分布式锁</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(StringRedisTemplate.class)
public class RedisDistributedLockImpl implements RedisDistributedLock {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 锁的前缀
     */
    private static final String LOCK_PREFIX = "distributed_lock:";

    /**
     * Lua脚本 - 释放锁（保证原子性）
     * 只有当锁存在且值匹配时才删除
     */
    private static final String UNLOCK_LUA_SCRIPT =
            "if redis.call('get', KEYS[1]) == ARGV[1] then " +
            "    return redis.call('del', KEYS[1]) " +
            "else " +
            "    return 0 " +
            "end";

    @Override
    public boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit) {
        try {
            String key = LOCK_PREFIX + lockKey;
            
            // SET NX EX：key不存在时设置，并设置过期时间
            Boolean result = stringRedisTemplate.opsForValue()
                    .setIfAbsent(key, requestId, expireTime, timeUnit);
            
            if (Boolean.TRUE.equals(result)) {
                log.debug("获取分布式锁成功: lockKey={}, requestId={}, expireTime={}{}", 
                        lockKey, requestId, expireTime, timeUnit);
                return true;
            } else {
                log.debug("获取分布式锁失败（锁已被占用）: lockKey={}", lockKey);
                return false;
            }
        } catch (Exception e) {
            log.error("获取分布式锁异常: lockKey={}, requestId={}", lockKey, requestId, e);
            return false;
        }
    }

    @Override
    public boolean tryLock(String lockKey, String requestId, long expireTime, TimeUnit timeUnit,
                          long retryInterval, int maxRetryTimes) {
        int retryCount = 0;
        
        while (retryCount < maxRetryTimes) {
            // 尝试获取锁
            boolean acquired = tryLock(lockKey, requestId, expireTime, timeUnit);
            if (acquired) {
                return true;
            }
            
            // 获取失败，等待后重试
            retryCount++;
            if (retryCount < maxRetryTimes) {
                try {
                    Thread.sleep(retryInterval);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("获取锁重试被中断: lockKey={}", lockKey);
                    return false;
                }
            }
        }
        
        log.warn("获取分布式锁失败（重试{}次后放弃）: lockKey={}", maxRetryTimes, lockKey);
        return false;
    }

    @Override
    public boolean unlock(String lockKey, String requestId) {
        try {
            String key = LOCK_PREFIX + lockKey;
            
            // 使用Lua脚本确保原子性：只有持有锁的请求才能释放
            DefaultRedisScript<Long> script = new DefaultRedisScript<>(UNLOCK_LUA_SCRIPT, Long.class);
            Long result = stringRedisTemplate.execute(
                    script,
                    Collections.singletonList(key),
                    requestId
            );
            
            boolean success = result != null && result > 0;
            if (success) {
                log.debug("释放分布式锁成功: lockKey={}, requestId={}", lockKey, requestId);
            } else {
                log.warn("释放分布式锁失败（锁不存在或requestId不匹配）: lockKey={}, requestId={}", lockKey, requestId);
            }
            
            return success;
        } catch (Exception e) {
            log.error("释放分布式锁异常: lockKey={}, requestId={}", lockKey, requestId, e);
            return false;
        }
    }

    @Override
    public boolean isLocked(String lockKey) {
        try {
            String key = LOCK_PREFIX + lockKey;
            Boolean exists = stringRedisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("检查锁是否存在异常: lockKey={}", lockKey, e);
            return false;
        }
    }

    @Override
    public long getExpireTime(String lockKey) {
        try {
            String key = LOCK_PREFIX + lockKey;
            Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
            return ttl != null ? ttl : -2;
        } catch (Exception e) {
            log.error("获取锁过期时间异常: lockKey={}", lockKey, e);
            return -2;
        }
    }
}
