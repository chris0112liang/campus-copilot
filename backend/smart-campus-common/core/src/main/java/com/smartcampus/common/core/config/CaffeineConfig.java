package com.smartcampus.common.core.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine本地缓存配置
 * 
 * 特性：
 * - 高性能（比Guava快5倍，比ConcurrentHashMap快3倍）
 * - 自动过期（基于时间）
 * - 自动驱逐（基于容量）
 * - 统计功能（命中率、加载时间等）
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "cache.local.enabled", havingValue = "true", matchIfMissing = true)
public class CaffeineConfig {

    /**
     * 默认本地缓存
     * 
     * 配置说明：
     * - 最大容量：10000条
     * - 写入后5分钟过期
     * - 启用统计功能
     * - 移除监听器（记录日志）
     */
    @Bean
    @Primary
    public Cache<String, Object> localCache() {
        Cache<String, Object> cache = Caffeine.newBuilder()
                // 最大容量（超过自动驱逐）
                .maximumSize(10000)
                
                // 写入后过期时间
                .expireAfterWrite(5, TimeUnit.MINUTES)
                
                // 访问后过期时间（可选，与expireAfterWrite二选一）
                // .expireAfterAccess(10, TimeUnit.MINUTES)
                
                // 初始容量
                .initialCapacity(100)
                
                // 启用统计功能
                .recordStats()
                
                // 移除监听器（记录日志）
                .removalListener((key, value, cause) -> {
                    log.debug("本地缓存移除: key={}, cause={}", key, cause);
                })
                
                // 构建缓存
                .build();

        log.info("Caffeine本地缓存初始化成功: maxSize=10000, expireAfterWrite=5min");
        return cache;
    }

    /**
     * 用户缓存（单独配置，过期时间更长）
     */
    @Bean
    public Cache<String, Object> userCache() {
        Cache<String, Object> cache = Caffeine.newBuilder()
                .maximumSize(5000)
                .expireAfterWrite(30, TimeUnit.MINUTES)  // 30分钟过期
                .recordStats()
                .build();

        log.info("用户缓存初始化成功: maxSize=5000, expireAfterWrite=30min");
        return cache;
    }

    /**
     * 字典缓存（长期缓存，较少变动）
     */
    @Bean
    public Cache<String, Object> dictCache() {
        Cache<String, Object> cache = Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(24, TimeUnit.HOURS)  // 24小时过期
                .recordStats()
                .build();

        log.info("字典缓存初始化成功: maxSize=1000, expireAfterWrite=24h");
        return cache;
    }

    /**
     * 菜单缓存（长期缓存）
     */
    @Bean
    public Cache<String, Object> menuCache() {
        Cache<String, Object> cache = Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(1, TimeUnit.HOURS)  // 1小时过期
                .recordStats()
                .build();

        log.info("菜单缓存初始化成功: maxSize=500, expireAfterWrite=1h");
        return cache;
    }

    /**
     * 热点数据缓存（访问频繁的数据，如首页统计）
     */
    @Bean
    public Cache<String, Object> hotDataCache() {
        Cache<String, Object> cache = Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(1, TimeUnit.MINUTES)  // 1分钟过期（快速更新）
                .recordStats()
                .build();

        log.info("热点数据缓存初始化成功: maxSize=100, expireAfterWrite=1min");
        return cache;
    }
}
