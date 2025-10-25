package com.smartcampus.common.util.web;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

/**
 * Redis限流工具类（使用Lua脚本保证原子性）
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 使用Lua脚本实现滑动窗口限流算法，保证操作的原子性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitUtil {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 滑动窗口限流Lua脚本
     */
    private static final String SLIDING_WINDOW_LUA_SCRIPT = """
        -- 获取参数
        local key = KEYS[1]           -- Redis Key
        local limit = tonumber(ARGV[1])  -- 限流次数
        local window = tonumber(ARGV[2]) -- 时间窗口（秒）

        -- 获取当前时间戳
        local current_time = tonumber(redis.call('TIME')[1])

        -- 计算窗口起始时间
        local window_start = current_time - window

        -- 移除窗口外的记录
        redis.call('ZREMRANGEBYSCORE', key, '-inf', window_start)

        -- 获取窗口内的请求数
        local current_count = redis.call('ZCARD', key)

        -- 检查是否超过限制
        if current_count < limit then
            -- 添加当前请求
            redis.call('ZADD', key, current_time, current_time)
            -- 设置过期时间
            redis.call('EXPIRE', key, window + 1)
            -- 返回剩余可用次数
            return limit - current_count - 1
        else
            -- 返回-1表示被限流
            return -1
        end
    """;

    /**
     * 令牌桶限流Lua脚本
     */
    private static final String TOKEN_BUCKET_LUA_SCRIPT = """
        -- 获取参数
        local key = KEYS[1]              -- Redis Key
        local rate = tonumber(ARGV[1])   -- 每秒生成的令牌数
        local capacity = tonumber(ARGV[2]) -- 桶容量
        local tokens = tonumber(ARGV[3])  -- 请求的令牌数
        local timestamp = tonumber(ARGV[4]) -- 当前时间戳

        -- 获取桶信息
        local bucket_info = redis.call('HMGET', key, 'tokens', 'last_fill')
        local current_tokens = tonumber(bucket_info[1]) or capacity
        local last_fill = tonumber(bucket_info[2]) or timestamp

        -- 计算新生成的令牌数
        local elapsed = math.max(0, timestamp - last_fill)
        local filled_tokens = math.min(capacity, current_tokens + elapsed * rate)

        -- 判断令牌是否足够
        if filled_tokens >= tokens then
            -- 消耗令牌
            local remaining_tokens = filled_tokens - tokens
            redis.call('HSET', key, 'tokens', remaining_tokens, 'last_fill', timestamp)
            redis.call('EXPIRE', key, capacity / rate + 1)
            return remaining_tokens
        else
            -- 令牌不足，更新时间但不消耗令牌
            redis.call('HSET', key, 'tokens', filled_tokens, 'last_fill', timestamp)
            redis.call('EXPIRE', key, capacity / rate + 1)
            return -1
        end
    """;

    /**
     * 固定窗口限流Lua脚本
     */
    private static final String FIXED_WINDOW_LUA_SCRIPT = """
        -- 获取参数
        local key = KEYS[1]           -- Redis Key
        local limit = tonumber(ARGV[1])  -- 限流次数
        local window = tonumber(ARGV[2]) -- 时间窗口（秒）

        -- 获取当前计数
        local current = redis.call('INCR', key)

        -- 如果是第一次访问，设置过期时间
        if current == 1 then
            redis.call('EXPIRE', key, window)
        end

        -- 判断是否超过限制
        if current <= limit then
            return limit - current
        else
            return -1
        end
    """;

    private DefaultRedisScript<Long> slidingWindowScript;
    private DefaultRedisScript<Long> tokenBucketScript;
    private DefaultRedisScript<Long> fixedWindowScript;

    @PostConstruct
    public void init() {
        // 初始化滑动窗口脚本
        slidingWindowScript = new DefaultRedisScript<>();
        slidingWindowScript.setScriptText(SLIDING_WINDOW_LUA_SCRIPT);
        slidingWindowScript.setResultType(Long.class);

        // 初始化令牌桶脚本
        tokenBucketScript = new DefaultRedisScript<>();
        tokenBucketScript.setScriptText(TOKEN_BUCKET_LUA_SCRIPT);
        tokenBucketScript.setResultType(Long.class);

        // 初始化固定窗口脚本
        fixedWindowScript = new DefaultRedisScript<>();
        fixedWindowScript.setScriptText(FIXED_WINDOW_LUA_SCRIPT);
        fixedWindowScript.setResultType(Long.class);

        log.info("限流Lua脚本初始化完成");
    }

    /**
     * 滑动窗口限流
     *
     * @param key    限流Key
     * @param limit  限流次数
     * @param window 时间窗口（秒）
     * @return 剩余可用次数，-1表示被限流
     */
    public Long slidingWindowLimit(String key, int limit, int window) {
        try {
            List<String> keys = Arrays.asList(key);
            Long result = stringRedisTemplate.execute(
                slidingWindowScript,
                keys,
                String.valueOf(limit),
                String.valueOf(window)
            );

            if (result != null && result >= 0) {
                log.debug("滑动窗口限流通过：key={}, 剩余次数={}", key, result);
            } else {
                log.warn("滑动窗口限流拦截：key={}", key);
            }

            return result;
        } catch (Exception e) {
            log.error("滑动窗口限流异常：key={}", key, e);
            return 0L; // 异常时允许通过
        }
    }

    /**
     * 令牌桶限流
     *
     * @param key      限流Key
     * @param rate     令牌生成速率（个/秒）
     * @param capacity 桶容量
     * @param tokens   请求的令牌数
     * @return 剩余令牌数，-1表示被限流
     */
    public Long tokenBucketLimit(String key, int rate, int capacity, int tokens) {
        try {
            long timestamp = System.currentTimeMillis() / 1000;
            List<String> keys = Arrays.asList(key);
            Long result = stringRedisTemplate.execute(
                tokenBucketScript,
                keys,
                String.valueOf(rate),
                String.valueOf(capacity),
                String.valueOf(tokens),
                String.valueOf(timestamp)
            );

            if (result != null && result >= 0) {
                log.debug("令牌桶限流通过：key={}, 剩余令牌={}", key, result);
            } else {
                log.warn("令牌桶限流拦截：key={}", key);
            }

            return result;
        } catch (Exception e) {
            log.error("令牌桶限流异常：key={}", key, e);
            return 0L; // 异常时允许通过
        }
    }

    /**
     * 固定窗口限流
     *
     * @param key    限流Key
     * @param limit  限流次数
     * @param window 时间窗口（秒）
     * @return 剩余可用次数，-1表示被限流
     */
    public Long fixedWindowLimit(String key, int limit, int window) {
        try {
            List<String> keys = Arrays.asList(key);
            Long result = stringRedisTemplate.execute(
                fixedWindowScript,
                keys,
                String.valueOf(limit),
                String.valueOf(window)
            );

            if (result != null && result >= 0) {
                log.debug("固定窗口限流通过：key={}, 剩余次数={}", key, result);
            } else {
                log.warn("固定窗口限流拦截：key={}", key);
            }

            return result;
        } catch (Exception e) {
            log.error("固定窗口限流异常：key={}", key, e);
            return 0L; // 异常时允许通过
        }
    }

    /**
     * 检查是否被限流（默认使用滑动窗口）
     *
     * @param key    限流Key
     * @param limit  限流次数
     * @param window 时间窗口（秒）
     * @return true-允许通过，false-被限流
     */
    public boolean isAllowed(String key, int limit, int window) {
        Long result = slidingWindowLimit(key, limit, window);
        return result != null && result >= 0;
    }

    /**
     * 检查是否被限流（使用令牌桶）
     *
     * @param key      限流Key
     * @param rate     令牌生成速率（个/秒）
     * @param capacity 桶容量
     * @return true-允许通过，false-被限流
     */
    public boolean isAllowedByTokenBucket(String key, int rate, int capacity) {
        Long result = tokenBucketLimit(key, rate, capacity, 1);
        return result != null && result >= 0;
    }

    /**
     * 重置限流计数
     *
     * @param key 限流Key
     */
    public void reset(String key) {
        stringRedisTemplate.delete(key);
        log.info("重置限流计数：key={}", key);
    }

    /**
     * 获取当前计数（仅适用于固定窗口）
     *
     * @param key 限流Key
     * @return 当前计数
     */
    public Long getCurrentCount(String key) {
        String count = stringRedisTemplate.opsForValue().get(key);
        return count != null ? Long.parseLong(count) : 0L;
    }
}