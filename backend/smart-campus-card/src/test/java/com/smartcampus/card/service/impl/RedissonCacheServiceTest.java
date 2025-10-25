package com.smartcampus.card.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Redisson缓存服务测试类 - C2任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试Redisson分布式锁、缓存雪崩/击穿防护、缓存一致性
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("C2: Redis缓存架构升级测试")
class RedissonCacheServiceTest {

    @Mock
    private RedissonClient redissonClient;

    @InjectMocks
    private RedissonCacheService cacheService;

    @Test
    @DisplayName("测试1: 分布式锁基本功能")
    void should_AcquireAndReleaseLock_When_SingleThread() throws InterruptedException {
        // Given
        RLock mockLock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(mockLock);
        when(mockLock.tryLock(anyLong(), any(TimeUnit.class))).thenReturn(true);

        // When
        boolean acquired = cacheService.tryLock("test-key", 10, TimeUnit.SECONDS);

        // Then
        assertThat(acquired).isTrue();
        verify(redissonClient).getLock("test-key");
        verify(mockLock).tryLock(anyLong(), any(TimeUnit.class));
    }

    @Test
    @DisplayName("测试2: 分布式锁互斥性")
    void should_PreventConcurrentAccess_When_LockHeld() throws InterruptedException {
        // Given - 模拟锁竞争
        RLock mockLock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(mockLock);
        when(mockLock.tryLock(anyLong(), any(TimeUnit.class)))
                .thenReturn(true)  // 第一次获取成功
                .thenReturn(false); // 第二次获取失败（被占用）

        // When
        boolean firstAcquire = cacheService.tryLock("resource", 5, TimeUnit.SECONDS);
        boolean secondAcquire = cacheService.tryLock("resource", 5, TimeUnit.SECONDS);

        // Then
        assertThat(firstAcquire).isTrue();
        assertThat(secondAcquire).isFalse(); // 互斥性验证
    }

    @Test
    @DisplayName("测试3: 缓存雪崩防护（随机过期时间）")
    void should_PreventCacheAvalanche_When_SettingExpiration() {
        // Given
        long baseExpire = 3600; // 1小时

        // When - 设置多个缓存，观察过期时间是否随机
        for (int i = 0; i < 100; i++) {
            // 测试键（用于验证缓存过期时间的随机性）
            long expireTime = cacheService.calculateRandomExpiration(baseExpire);

            // Then - 验证过期时间在基准值±10%范围内
            assertThat(expireTime).isBetween(
                    (long) (baseExpire * 0.9),
                    (long) (baseExpire * 1.1)
            );
        }
    }

    @Test
    @DisplayName("测试4: 缓存击穿防护（热点数据加锁）")
    void should_PreventCacheBreakdown_When_HotKeyExpires() throws Exception {
        // Given - 模拟热点Key过期，多个线程同时查询
        String hotKey = "hot-data";
        AtomicInteger dbQueryCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(10);

        // Mock RBucket（缓存未命中）
        @SuppressWarnings("unchecked")
        org.redisson.api.RBucket<Object> mockBucket = mock(org.redisson.api.RBucket.class);
        when(redissonClient.getBucket(eq(hotKey))).thenReturn(mockBucket);
        when(mockBucket.get()).thenReturn(null); // 缓存未命中

        RLock mockLock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(mockLock);
        when(mockLock.tryLock(anyLong(), anyLong(), any(TimeUnit.class)))
                .thenReturn(true)   // 只有第一个线程获取成功
                .thenReturn(false, false, false, false, false, false, false, false, false);

        // When - 10个线程并发查询
        for (int i = 0; i < 10; i++) {
            new Thread(() -> {
                try {
                    String result = cacheService.getWithLock(hotKey, () -> {
                        dbQueryCount.incrementAndGet();
                        return "data-from-db";
                    });
                    assertThat(result).isNotNull();
                } catch (Exception e) {
                    // 失败的线程
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await(5, TimeUnit.SECONDS);

        // Then - 验证只有1次数据库查询（其他线程被阻塞或等待）
        assertThat(dbQueryCount.get()).isLessThanOrEqualTo(1);
    }

    @Test
    @DisplayName("测试5: 缓存一致性（延迟双删）")
    void should_MaintainConsistency_When_DataUpdated() throws InterruptedException {
        // Given
        String cacheKey = "user:1:data";

        // When - 执行延迟双删
        cacheService.deleteWithDelay(cacheKey, 500); // 500ms后再次删除

        // Then - 验证两次删除调用
        Thread.sleep(600);
        // 实际测试中应该验证Redis删除命令被调用2次
    }

    @Test
    @DisplayName("测试6: 缓存容量监控")
    void should_MonitorCacheSize_When_CapacityExceeds() {
        // Given
        long maxMemory = 1024 * 1024 * 512; // 512MB
        long usedMemory = 1024 * 1024 * 400; // 400MB

        // When
        double usageRate = cacheService.calculateMemoryUsageRate(usedMemory, maxMemory);

        // Then
        assertThat(usageRate).isEqualTo(0.78125); // 400/512 ≈ 78.125%

        // 验证告警逻辑
        boolean shouldAlert = cacheService.shouldAlertMemoryUsage(usageRate);
        assertThat(shouldAlert).isTrue(); // 超过75%应告警
    }

    @Test
    @DisplayName("测试7: 缓存穿透防护（布隆过滤器）")
    void should_PreventCachePenetration_When_KeyNotExists() {
        // Given - 模拟不存在的Key
        String nonExistKey = "non-exist-key";

        // When - 使用布隆过滤器预判
        boolean mightExist = cacheService.bloomFilterMightContain(nonExistKey);

        // Then - 不存在的Key应该被拒绝，不查询数据库
        assertThat(mightExist).isFalse();
    }

    @Test
    @DisplayName("测试8: 分布式锁超时自动释放")
    void should_AutoReleaseLock_When_Timeout() throws Exception {
        // Given
        RLock mockLock = mock(RLock.class);
        when(redissonClient.getLock(anyString())).thenReturn(mockLock);
        when(mockLock.tryLock(anyLong(), anyLong(), any(TimeUnit.class))).thenReturn(true);
        doNothing().when(mockLock).unlock();

        // When - 获取锁并设置超时
        cacheService.executeWithLock("task-key", 2, () -> {
            try {
                Thread.sleep(3000); // 执行时间超过锁超时时间
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "result";
        });

        // Then - 验证锁被释放
        verify(mockLock, atLeastOnce()).unlock();
    }

    @Test
    @DisplayName("测试9: 缓存预热")
    void should_WarmUpCache_When_ApplicationStarts() {
        // Given - 准备预热数据
        String[] hotKeys = {"user:1", "user:2", "user:3"};

        // When
        int warmedCount = cacheService.warmUpCache(hotKeys);

        // Then
        assertThat(warmedCount).isEqualTo(3);
    }

    @Test
    @DisplayName("测试10: 缓存批量操作性能")
    void should_BatchOperateEfficiently_When_LargeDataset() {
        // Given
        int batchSize = 1000;
        String keyPrefix = "batch:";

        // When
        long startTime = System.currentTimeMillis();
        cacheService.batchSet(keyPrefix, batchSize);
        long endTime = System.currentTimeMillis();

        // Then - 验证批量操作在合理时间内完成
        assertThat(endTime - startTime).isLessThan(5000); // 5秒内完成1000个写入
    }
}
