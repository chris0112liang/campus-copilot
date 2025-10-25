package com.smartcampus.common.cache;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 多级缓存管理器
 * 
 * 三级缓存策略：
 * L1: 本地缓存（Caffeine，响应时间<1ms）
 * L2: Redis缓存（响应时间<10ms）
 * L3: 数据库（响应时间<100ms）
 * 
 * 使用示例：
 * <pre>
 * User user = cacheManager.get(
 *     "user:" + id,
 *     User.class,
 *     () -> userMapper.selectById(id),
 *     1, TimeUnit.HOURS
 * );
 * </pre>
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MultiLevelCacheManager {

    private final CacheTemplate cacheTemplate;
    private final CacheGovernanceProperties properties;

    /**
     * 获取缓存数据（三级缓存）
     * 
     * @param key 缓存Key
     * @param valueType 值类型
     * @param loader 数据加载器（从数据库加载）
     * @param ttl 过期时间
     * @param unit 时间单位
     * @return 缓存数据
     */
    public <T> T get(String key, Class<T> valueType, Function<String, T> loader, long ttl, TimeUnit unit) {
        CacheRequest<T> request = CacheRequest.<T>builder()
            .key(key)
            .valueType(valueType)
            .loader(() -> loader.apply(key))
            .ttl(ttl)
            .timeUnit(unit)
            .refreshAhead(properties.getRefreshAhead())
            .cacheNull(properties.isCacheNullValue())
            .nullTtl(properties.getNullValueTtl())
            .hotKeyProtection(true)
            .build();
        return cacheTemplate.get(request);
    }

    /**
     * 仅从本地缓存获取（L1）
     * 
     * @param key 缓存Key
     * @return 缓存数据
     */
    public Object getFromLocal(String key) {
        return cacheTemplate.getLocal(key);
    }

    /**
     * 仅从Redis缓存获取（L2）
     * 
     * @param key 缓存Key
     * @return 缓存数据
     */
    public Object getFromRedis(String key) {
        return cacheTemplate.getRedis(key);
    }

    /**
     * 同时写入本地和Redis缓存
     * 
     * @param key 缓存Key
     * @param value 缓存值
     * @param ttl 过期时间
     * @param unit 时间单位
     */
    public void put(String key, Object value, long ttl, TimeUnit unit) {
        cacheTemplate.put(key, value, ttl, unit);
    }

    /**
     * 删除缓存（同时删除本地和Redis）
     * 
     * @param key 缓存Key
     */
    public void evict(String key) {
        cacheTemplate.evict(key);
    }

    /**
     * 批量删除缓存（按前缀）
     * 
     * @param prefix 缓存Key前缀
     */
    public void evictByPrefix(String prefix) {
        cacheTemplate.evictByPrefix(prefix);
    }

    /**
     * 清空所有缓存
     */
    public void clear() {
        cacheTemplate.clear();
    }

    /**
     * 获取本地缓存统计信息
     * 
     * @return 缓存统计
     */
    public CacheStats getLocalCacheStats() {
        return cacheTemplate.getLocalStats();
    }

    /**
     * 打印缓存统计信息
     */
    public void printCacheStats() {
        CacheStats stats = cacheTemplate.getLocalStats();

        log.info("===========================================");
        log.info("本地缓存统计（Caffeine）");
        log.info("===========================================");
        log.info("请求次数: {}", stats.requestCount());
        log.info("命中次数: {}", stats.hitCount());
        log.info("未命中次数: {}", stats.missCount());
        log.info("命中率: {}%", formatPercent(stats.hitRate()));
        log.info("未命中率: {}%", formatPercent(stats.missRate()));
        log.info("加载成功次数: {}", stats.loadSuccessCount());
        log.info("加载失败次数: {}", stats.loadFailureCount());
        log.info("平均加载时间: {}ns", stats.averageLoadPenalty());
        log.info("驱逐次数: {}", stats.evictionCount());
        log.info("===========================================");
    }


    /**
     * 百分比格式化，两位小数
     */
    private String formatPercent(double ratio) {
        return String.format("%.2f", ratio * 100);
    }


    /**
     * 预热缓存
     * 
     * @param key 缓存Key
     * @param value 缓存值
     * @param ttl 过期时间
     * @param unit 时间单位
     */
    public void warmUp(String key, Object value, long ttl, TimeUnit unit) {
        cacheTemplate.put(key, value, ttl, unit);
        log.debug("缓存预热: key={}", key);
    }
}
