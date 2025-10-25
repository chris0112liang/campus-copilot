package com.smartcampus.common.util.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis缓存工具类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供缓存操作的工具方法，包括缓存清理、批量删除等功能
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final CacheManager cacheManager;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 清除指定缓存
     *
     * @param cacheName 缓存名称
     */
    public void clearCache(String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
            log.info("清除缓存：{}", cacheName);
        }
    }

    /**
     * 清除所有缓存
     */
    public void clearAllCaches() {
        Collection<String> cacheNames = cacheManager.getCacheNames();
        for (String cacheName : cacheNames) {
            clearCache(cacheName);
        }
        log.info("清除所有缓存，共{}个", cacheNames.size());
    }

    /**
     * 清除指定缓存中的某个key
     *
     * @param cacheName 缓存名称
     * @param key 缓存key
     */
    public void evictCache(String cacheName, Object key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.evict(key);
            log.debug("清除缓存 {} 中的 key: {}", cacheName, key);
        }
    }

    /**
     * 批量清除指定缓存中的keys
     *
     * @param cacheName 缓存名称
     * @param keys 缓存keys
     */
    public void evictCaches(String cacheName, Collection<?> keys) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            for (Object key : keys) {
                cache.evict(key);
            }
            log.debug("批量清除缓存 {} 中的 {} 个key", cacheName, keys.size());
        }
    }

    /**
     * 判断缓存是否存在
     *
     * @param cacheName 缓存名称
     * @param key 缓存key
     * @return 是否存在
     */
    public boolean hasCache(String cacheName, Object key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            return cache.get(key) != null;
        }
        return false;
    }

    /**
     * 获取缓存值
     *
     * @param cacheName 缓存名称
     * @param key 缓存key
     * @param type 返回类型
     * @return 缓存值
     */
    public <T> T getCacheValue(String cacheName, Object key, Class<T> type) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            Cache.ValueWrapper wrapper = cache.get(key);
            if (wrapper != null) {
                Object value = wrapper.get();
                if (type.isInstance(value)) {
                    return type.cast(value);
                }
            }
        }
        return null;
    }

    /**
     * 手动设置缓存
     *
     * @param cacheName 缓存名称
     * @param key 缓存key
     * @param value 缓存值
     */
    public void putCache(String cacheName, Object key, Object value) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.put(key, value);
            log.debug("设置缓存 {} 中的 key: {}", cacheName, key);
        }
    }

    /**
     * 通过Redis模板直接删除匹配的key
     *
     * @param pattern 匹配模式
     */
    public void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.info("删除匹配模式 {} 的缓存，共{}个", pattern, keys.size());
        }
    }

    /**
     * 设置缓存过期时间
     *
     * @param key 缓存key
     * @param timeout 过期时间
     * @param unit 时间单位
     */
    public void expire(String key, long timeout, TimeUnit unit) {
        redisTemplate.expire(key, timeout, unit);
        log.debug("设置缓存 {} 过期时间为 {} {}", key, timeout, unit);
    }

    /**
     * 获取缓存过期时间
     *
     * @param key 缓存key
     * @return 过期时间（秒）
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    /**
     * 判断key是否存在
     *
     * @param key 缓存key
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 获取所有缓存名称
     *
     * @return 缓存名称集合
     */
    public Collection<String> getCacheNames() {
        return cacheManager.getCacheNames();
    }

    /**
     * 清理用户相关缓存
     *
     * @param userId 用户ID
     */
    public void clearUserCache(Long userId) {
        // 清除用户信息缓存
        evictCache("userCache", userId);
        evictCache("userDetailsCache", "user:" + userId);

        // 清除用户权限缓存
        evictCache("permissionCache", "user:" + userId);
        evictCache("roleCache", "user:" + userId);
        evictCache("menuCache", "user:" + userId);

        log.info("清除用户 {} 的所有缓存", userId);
    }

    /**
     * 清理角色相关缓存
     *
     * @param roleId 角色ID
     */
    public void clearRoleCache(Long roleId) {
        // 清除角色缓存
        evictCache("roleCache", roleId);

        // 清除所有用户的权限缓存（因为角色变更可能影响多个用户）
        clearCache("permissionCache");
        clearCache("menuCache");

        log.info("清除角色 {} 相关的所有缓存", roleId);
    }

    /**
     * 清理字典相关缓存
     *
     * @param dictType 字典类型
     */
    public void clearDictCache(String dictType) {
        evictCache("dictCache", dictType);
        evictCache("dictTypeCache", dictType);

        log.info("清除字典类型 {} 的缓存", dictType);
    }

    /**
     * 清理所有字典缓存
     */
    public void clearAllDictCache() {
        clearCache("dictCache");
        clearCache("dictTypeCache");

        log.info("清除所有字典缓存");
    }
}