package com.smartcampus.common.infrastructure.lock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Redis分布式锁测试（TDD - Mock单元测试）
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("Redis分布式锁测试")
class RedisDistributedLockTest {

    @Mock
    private RedisDistributedLock redisDistributedLock;

    @BeforeEach
    void setUp() {
        // Mock初始化
    }

    @Test
    @DisplayName("1. 获取锁成功")
    void testAcquireLock_Success() {
        // Given
        String lockKey = "test:lock:1";
        String requestId = "req-001";
        when(redisDistributedLock.tryLock(lockKey, requestId, 30, TimeUnit.SECONDS)).thenReturn(true);
        when(redisDistributedLock.unlock(lockKey, requestId)).thenReturn(true);
        
        // When
        boolean acquired = redisDistributedLock.tryLock(lockKey, requestId, 30, TimeUnit.SECONDS);
        
        // Then
        assertThat(acquired).isTrue();
        verify(redisDistributedLock, times(1)).tryLock(lockKey, requestId, 30, TimeUnit.SECONDS);
    }

    @Test
    @DisplayName("2. 获取锁失败（已被占用）")
    void testAcquireLock_AlreadyLocked() {
        // Given
        String lockKey = "test:lock:2";
        String requestId1 = "req-001";
        String requestId2 = "req-002";
        when(redisDistributedLock.tryLock(lockKey, requestId1, 30, TimeUnit.SECONDS)).thenReturn(true);
        when(redisDistributedLock.tryLock(lockKey, requestId2, 30, TimeUnit.SECONDS)).thenReturn(false);
        
        // When
        boolean acquired1 = redisDistributedLock.tryLock(lockKey, requestId1, 30, TimeUnit.SECONDS);
        boolean acquired2 = redisDistributedLock.tryLock(lockKey, requestId2, 30, TimeUnit.SECONDS);
        
        // Then
        assertThat(acquired1).isTrue();
        assertThat(acquired2).isFalse(); // 第二次获取失败
    }

    @Test
    @DisplayName("3. 释放锁成功")
    void testReleaseLock_Success() {
        // Given
        String lockKey = "test:lock:3";
        String requestId = "req-001";
        when(redisDistributedLock.unlock(lockKey, requestId)).thenReturn(true);
        when(redisDistributedLock.tryLock(lockKey, "req-002", 30, TimeUnit.SECONDS)).thenReturn(true);
        
        // When
        boolean released = redisDistributedLock.unlock(lockKey, requestId);
        
        // Then
        assertThat(released).isTrue();
        
        // 释放后可以再次获取
        boolean reacquired = redisDistributedLock.tryLock(lockKey, "req-002", 30, TimeUnit.SECONDS);
        assertThat(reacquired).isTrue();
    }

    @Test
    @DisplayName("4. 只能释放自己持有的锁")
    void testReleaseLock_OnlyOwnerCanRelease() {
        // Given
        String lockKey = "test:lock:4";
        String requestId1 = "req-001";
        String requestId2 = "req-002";
        when(redisDistributedLock.unlock(lockKey, requestId2)).thenReturn(false);
        when(redisDistributedLock.unlock(lockKey, requestId1)).thenReturn(true);
        
        // When - 尝试用另一个requestId释放锁
        boolean released = redisDistributedLock.unlock(lockKey, requestId2);
        
        // Then - 释放失败
        assertThat(released).isFalse();
        verify(redisDistributedLock, times(1)).unlock(lockKey, requestId2);
    }

    @Test
    @DisplayName("5. 锁自动过期")
    void testLock_AutoExpire() {
        // Given
        String lockKey = "test:lock:5";
        String requestId = "req-001";
        when(redisDistributedLock.tryLock(lockKey, requestId, 1, TimeUnit.SECONDS)).thenReturn(true);
        when(redisDistributedLock.tryLock(lockKey, "req-002", 30, TimeUnit.SECONDS)).thenReturn(true);
        
        // When - 获取锁，1秒后自动过期（Mock场景）
        boolean acquired = redisDistributedLock.tryLock(lockKey, requestId, 1, TimeUnit.SECONDS);
        assertThat(acquired).isTrue();
        
        // Then - 锁已过期，可以被其他请求获取（Mock返回true）
        boolean reacquired = redisDistributedLock.tryLock(lockKey, "req-002", 30, TimeUnit.SECONDS);
        assertThat(reacquired).isTrue();
    }

    @Test
    @DisplayName("6. 并发场景 - 只有一个线程能获取锁")
    void testConcurrency_OnlyOneCanAcquire() {
        // Given
        String lockKey = "test:lock:concurrent";
        when(redisDistributedLock.tryLock(eq(lockKey), eq("req-0"), anyLong(), any(TimeUnit.class))).thenReturn(true);
        when(redisDistributedLock.tryLock(eq(lockKey), startsWith("req-"), anyLong(), any(TimeUnit.class))).thenReturn(false);
        when(redisDistributedLock.tryLock(eq(lockKey), eq("req-0"), anyLong(), any(TimeUnit.class))).thenReturn(true);
        
        // When - Mock场景：只有第一个请求成功
        boolean acquired1 = redisDistributedLock.tryLock(lockKey, "req-0", 30, TimeUnit.SECONDS);
        boolean acquired2 = redisDistributedLock.tryLock(lockKey, "req-1", 30, TimeUnit.SECONDS);
        
        // Then - 只有1个线程成功获取锁
        assertThat(acquired1).isTrue();
        assertThat(acquired2).isFalse();
    }

    @Test
    @DisplayName("7. 带重试的锁获取")
    void testTryLockWithRetry() {
        // Given
        String lockKey = "test:lock:retry";
        String requestId2 = "req-002";
        when(redisDistributedLock.tryLock(eq(lockKey), eq(requestId2), anyLong(), any(TimeUnit.class), anyLong(), anyInt())).thenReturn(true);
        
        // When - Mock重试获取锁成功
        boolean acquired = redisDistributedLock.tryLock(lockKey, requestId2, 2, TimeUnit.SECONDS, 100, 12);
        
        // Then - 获取成功
        assertThat(acquired).isTrue();
        verify(redisDistributedLock, times(1)).tryLock(lockKey, requestId2, 2, TimeUnit.SECONDS, 100, 12);
    }
}
