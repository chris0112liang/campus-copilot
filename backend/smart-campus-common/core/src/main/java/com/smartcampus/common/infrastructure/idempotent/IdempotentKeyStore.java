package com.smartcampus.common.infrastructure.idempotent;

import java.time.Duration;

/**
 * 幂等键存储
 */
public interface IdempotentKeyStore {

    /**
     * 尝试写入幂等键
     */
    boolean tryLock(String key, Duration ttl);

    /**
     * 释放幂等键
     */
    void release(String key);
}
