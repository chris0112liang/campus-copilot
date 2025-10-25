package com.smartcampus.common.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.support.NullValue;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Supplier;

/**
 * 缓存模板，封装多级缓存访问
 */
@Slf4j
@Component
public class CacheTemplate {

    private final Cache<String, Object> localCache;
    private final RedisTemplate<String, Object> redisTemplate;
    private final CacheGovernanceProperties properties;
    private final ThreadPoolTaskExecutor cacheRefreshExecutor;
    private final CircuitBreaker cacheRedisCircuitBreaker;
    private final MeterRegistry meterRegistry;

    private final Cache<String, LongAdder> hotKeyCounter;
    private final Set<String> refreshingKeys = ConcurrentHashMap.newKeySet();

    public CacheTemplate(@Qualifier("localCache") Cache<String, Object> localCache,
                         RedisTemplate<String, Object> redisTemplate,
                         CacheGovernanceProperties properties,
                         @Qualifier("cacheRefreshExecutor") ThreadPoolTaskExecutor cacheRefreshExecutor,
                         @Qualifier("cacheRedisCircuitBreaker") CircuitBreaker cacheRedisCircuitBreaker,
                         MeterRegistry meterRegistry) {
        this.localCache = localCache;
        this.redisTemplate = redisTemplate;
        this.properties = properties;
        this.cacheRefreshExecutor = cacheRefreshExecutor;
        this.cacheRedisCircuitBreaker = cacheRedisCircuitBreaker;
        this.meterRegistry = meterRegistry != null ? meterRegistry : new SimpleMeterRegistry();
        this.hotKeyCounter = Caffeine.newBuilder()
            .expireAfterWrite(properties.getHotKeyWindow())
            .maximumSize(10_000)
            .build();
    }

    public Object getLocal(String key) {
        return localCache.getIfPresent(key);
    }

    public Object getRedis(String key) {
        return getFromRedis(key);
    }

    public CacheStats getLocalStats() {
        return localCache.stats();
    }

    public <T> T get(CacheRequest<T> request) {
        Objects.requireNonNull(request.getKey(), "缓存key不能为空");
        Objects.requireNonNull(request.getLoader(), "缓存loader不能为空");
        String key = request.getKey();

        Object localValue = localCache.getIfPresent(key);
        if (localValue != null) {
            scheduleRefreshIfNecessary(key, request);
            incrementHotKeyCounter(key, request);
            return unwrap(localValue, request.getValueType());
        }

        Object redisValue = getFromRedis(key);
        if (redisValue != null) {
            localCache.put(key, redisValue);
            scheduleRefreshIfNecessary(key, request);
            incrementHotKeyCounter(key, request);
            return unwrap(redisValue, request.getValueType());
        }

        T loaded = loadData(request);
        if (loaded != null || request.isCacheNull()) {
            storeValue(key, loaded, request);
        }
        incrementHotKeyCounter(key, request);
        return loaded;
    }

    public void put(String key, Object value, long ttl, TimeUnit unit) {
        // Duration ttlDuration = Duration.ofMillis(unit.toMillis(ttl)); // 预留用于Duration API
        storeValue(key, value, CacheRequest.builder()
            .key(key)
            .valueType(Object.class)
            .ttl(ttl)
            .timeUnit(unit)
            .refreshAhead(properties.getRefreshAhead())
            .cacheNull(properties.isCacheNullValue())
            .nullTtl(properties.getNullValueTtl())
            .hotKeyProtection(true)
            .loader(() -> value)
            .build());
    }

    public void evict(String key) {
        localCache.invalidate(key);
        deleteRedisKey(key);
    }

    public void evictByPrefix(String prefix) {
        localCache.invalidateAll();
        Set<String> keys = redisTemplate.keys(properties.getPrefix() + prefix + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    public void clear() {
        localCache.invalidateAll();
        Set<String> keys = redisTemplate.keys(properties.getPrefix() + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    private <T> T loadData(CacheRequest<T> request) {
        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Supplier<T> loader = request.getLoader();
            T result = executeWithRetry(loader, request.getKey());
            Timer.Builder builder = Timer.builder("cache.loader")
                .tags("key", request.getKey(), "status", "success");
            sample.stop(builder.register(meterRegistry));
            return result;
        } catch (Exception ex) {
            Timer.Builder builder = Timer.builder("cache.loader")
                .tags("key", request.getKey(), "status", "failure");
            sample.stop(builder.register(meterRegistry));
            throw ex;
        }
    }

    private <T> T executeWithRetry(Supplier<T> loader, String key) {
        int attempts = 0;
        RuntimeException lastEx = null;
        while (attempts < properties.getMaxRetry()) {
            try {
                return loader.get();
            } catch (RuntimeException ex) {
                lastEx = ex;
                attempts++;
                log.warn("缓存加载失败，key={}, attempt={}", key, attempts, ex);
                try {
                    Thread.sleep(properties.getRetryBackoff().toMillis());
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw ex;
                }
            }
        }
        throw lastEx != null ? lastEx : new RuntimeException("缓存加载失败");
    }

    private void storeValue(String key, Object value, CacheRequest<?> request) {
        Object storeValue = value;
        Duration ttl = request.ttlDuration();
        if (storeValue == null) {
            if (!request.isCacheNull()) {
                return;
            }
            storeValue = NullValue.INSTANCE;
            ttl = request.getNullTtl();
        }

        localCache.put(key, storeValue);

        final Object valueToStore = storeValue;
        final Duration ttlToUse = ttl;
        Runnable runnable = () -> redisTemplate.opsForValue()
            .set(properties.getPrefix() + key, valueToStore, ttlToUse);

        try {
            cacheRedisCircuitBreaker.decorateRunnable(runnable).run();
        } catch (CallNotPermittedException ex) {
            log.warn("Redis熔断，跳过写入，key={}", key);
        } catch (Exception ex) {
            log.error("写入Redis缓存失败，key={}", key, ex);
        }
    }

    private Object getFromRedis(String key) {
        try {
            return cacheRedisCircuitBreaker.decorateSupplier(() ->
                redisTemplate.opsForValue().get(properties.getPrefix() + key)
            ).get();
        } catch (CallNotPermittedException ex) {
            log.warn("Redis熔断，跳过读取，key={}", key);
            return null;
        } catch (Exception ex) {
            log.warn("读取Redis缓存失败，key={}", key, ex);
            return null;
        }
    }

    private void deleteRedisKey(String key) {
        try {
            cacheRedisCircuitBreaker.decorateRunnable(() ->
                redisTemplate.delete(properties.getPrefix() + key)
            ).run();
        } catch (CallNotPermittedException ex) {
            log.warn("Redis熔断，跳过删除，key={}", key);
        } catch (Exception ex) {
            log.warn("删除Redis缓存失败，key={}", key, ex);
        }
    }

    private <T> T unwrap(Object cacheValue, Class<T> valueType) {
        Object value = cacheValue instanceof NullValue ? null : cacheValue;
        if (value == null) {
            return null;
        }
        if (valueType.isInstance(value)) {
            return valueType.cast(value);
        }
        throw new IllegalStateException("缓存类型不匹配，期望=" + valueType + ", 实际=" + value.getClass());
    }

    private <T> void scheduleRefreshIfNecessary(String key, CacheRequest<T> request) {
        if (request.getRefreshAhead() == null || request.getRefreshAhead().isZero() || redisTemplate == null) {
            return;
        }
        Long expire = redisTemplate.getExpire(properties.getPrefix() + key, TimeUnit.SECONDS);
        if (expire == null || expire < 0) {
            return;
        }
        if (expire <= request.getRefreshAhead().toSeconds()) {
            if (refreshingKeys.add(key)) {
                cacheRefreshExecutor.submit(() -> {
                    try {
                        T value = request.getLoader().get();
                        if (value != null || request.isCacheNull()) {
                            storeValue(key, value, request);
                        }
                    } catch (Exception ex) {
                        log.warn("缓存刷新失败，key={}", key, ex);
                    } finally {
                        refreshingKeys.remove(key);
                    }
                });
            }
        }
    }

    private <T> void incrementHotKeyCounter(String key, CacheRequest<T> request) {
        if (!request.isHotKeyProtection()) {
            return;
        }
        LongAdder counter = hotKeyCounter.get(key, k -> new LongAdder());
        counter.increment();
        if (counter.intValue() >= properties.getHotKeyThreshold()) {
            hotKeyCounter.invalidate(key);
            if (refreshingKeys.add(key)) {
                cacheRefreshExecutor.submit(() -> {
                    try {
                        Object value = redisTemplate.opsForValue().get(properties.getPrefix() + key);
                        if (value != null) {
                            localCache.put(key, value);
                        }
                    } catch (Exception ex) {
                        log.debug("热点key预热失败，key={}", key, ex);
                    } finally {
                        refreshingKeys.remove(key);
                    }
                });
            }
        }
    }
}
