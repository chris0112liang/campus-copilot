package com.smartcampus.common.infrastructure.idempotent;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 基于Redis的幂等键存储
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisIdempotentKeyStore implements IdempotentKeyStore {

    private final RedisTemplate<String, Object> redisTemplate;
    private final CircuitBreaker cacheRedisCircuitBreaker;

    @Override
    public boolean tryLock(String key, Duration ttl) {
        try {
            return cacheRedisCircuitBreaker.decorateSupplier(() ->
                Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, "1", ttl))
            ).get();
        } catch (CallNotPermittedException ex) {
            log.warn("幂等控制熔断，跳过Redis校验，key={}", key);
            return false;
        } catch (Exception ex) {
            log.error("幂等键写入失败，key={}", key, ex);
            return false;
        }
    }

    @Override
    public void release(String key) {
        try {
            cacheRedisCircuitBreaker.decorateRunnable(() -> redisTemplate.delete(key)).run();
        } catch (CallNotPermittedException ex) {
            log.warn("幂等控制熔断，跳过释放，key={}", key);
        } catch (Exception ex) {
            log.warn("幂等键释放失败，key={}", key, ex);
        }
    }
}
