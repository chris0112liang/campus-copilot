package com.smartcampus.common.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 缓存辅助工具类
 * 
 * 提供便捷的缓存操作方法，简化Service层代码
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheHelper {

    private final MultiLevelCacheManager cacheManager;

    /**
     * 获取单个对象缓存（1小时过期）
     * 
     * @param prefix 缓存Key前缀（使用CacheNames常量）
     * @param id 对象ID
     * @param clazz 对象类型
     * @param loader 数据加载器
     * @return 缓存对象
     */
    public <T> T getById(String prefix, Long id, Class<T> clazz, Function<Long, T> loader) {
        return getById(prefix, id, clazz, loader, 1, TimeUnit.HOURS);
    }

    /**
     * 获取单个对象缓存（自定义过期时间）
     * 
     * @param prefix 缓存Key前缀
     * @param id 对象ID
     * @param clazz 对象类型
     * @param loader 数据加载器
     * @param ttl 过期时间
     * @param unit 时间单位
     * @return 缓存对象
     */
    public <T> T getById(String prefix, Long id, Class<T> clazz, Function<Long, T> loader, long ttl, TimeUnit unit) {
        String key = prefix + id;
        return cacheManager.get(
            key,
            clazz,
            k -> loader.apply(id),
            ttl,
            unit
        );
    }

    /**
     * 获取列表缓存（30分钟过期）
     * 
     * @param key 完整缓存Key
     * @param loader 数据加载器
     * @return 缓存列表
     */
    public <T> List<T> getList(String key, Function<String, List<T>> loader) {
        return getList(key, loader, 30, TimeUnit.MINUTES);
    }

    /**
     * 获取列表缓存（自定义过期时间）
     * 
     * @param key 完整缓存Key
     * @param loader 数据加载器
     * @param ttl 过期时间
     * @param unit 时间单位
     * @return 缓存列表
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getList(String key, Function<String, List<T>> loader, long ttl, TimeUnit unit) {
        // 使用Object作为中间类型来避免泛型类型推断问题
        return (List<T>) cacheManager.get(
            key,
            (Class<Object>) (Class<?>) List.class,
            (Function<String, Object>) (Function<?, ?>) loader,
            ttl,
            unit
        );
    }

    /**
     * 删除单个对象缓存
     * 
     * @param prefix 缓存Key前缀
     * @param id 对象ID
     */
    public void evictById(String prefix, Long id) {
        String key = prefix + id;
        cacheManager.evict(key);
        log.debug("删除缓存: {}", key);
    }

    /**
     * 批量删除缓存（按前缀）
     * 
     * @param prefix 缓存Key前缀
     */
    public void evictByPrefix(String prefix) {
        cacheManager.evictByPrefix(prefix);
        log.debug("批量删除缓存: prefix={}", prefix);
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
        cacheManager.warmUp(key, value, ttl, unit);
    }

    /**
     * 查看缓存统计
     */
    public void printStats() {
        cacheManager.printCacheStats();
    }
}
