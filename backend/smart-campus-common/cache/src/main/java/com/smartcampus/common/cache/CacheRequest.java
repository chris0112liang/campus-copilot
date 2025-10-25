package com.smartcampus.common.cache;

import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存请求
 */
@Getter
@Builder
public class CacheRequest<T> {

    private final String key;
    private final Supplier<T> loader;
    private final Class<T> valueType;
    private final long ttl;
    private final TimeUnit timeUnit;
    private final boolean hotKeyProtection;
    private final Duration refreshAhead;
    private final boolean cacheNull;
    private final Duration nullTtl;

    public Duration ttlDuration() {
        return Duration.ofMillis(timeUnit.toMillis(ttl));
    }
}
