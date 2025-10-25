package com.smartcampus.common.persistence.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis服务工具类
 *
 * <p>封装Redis常用操作，提供统一的缓存接口</p>
 *
 * <h3>功能特性：</h3>
 * <ul>
 *   <li>基础操作：set、get、delete、exists</li>
 *   <li>过期时间：expire、getExpire</li>
 *   <li>批量操作：multiSet、multiGet、deleteKeys</li>
 *   <li>Hash操作：hSet、hGet、hGetAll、hDelete</li>
 *   <li>List操作：lPush、lPop、lRange</li>
 *   <li>Set操作：sAdd、sMembers、sIsMember</li>
 *   <li>ZSet操作：zAdd、zRange、zRangeByScore</li>
 *   <li>计数器：increment、decrement</li>
 *   <li>分布式锁：tryLock、unlock</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;

    // ========================================
    // 基础Key操作
    // ========================================

    /**
     * 设置缓存值（永久有效）
     *
     * @param key   缓存Key
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("Redis SET: key={}, value={}", key, value);
        } catch (Exception e) {
            log.error("Redis SET失败: key={}", key, e);
        }
    }

    /**
     * 设置缓存值（带过期时间）
     *
     * @param key     缓存Key
     * @param value   缓存值
     * @param timeout 过期时间（秒）
     */
    public void set(String key, Object value, long timeout) {
        set(key, value, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置缓存值（带过期时间和单位）
     *
     * @param key      缓存Key
     * @param value    缓存值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit timeUnit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
            log.debug("Redis SET: key={}, value={}, timeout={}{}",
                    key, value, timeout, timeUnit.name());
        } catch (Exception e) {
            log.error("Redis SET失败: key={}", key, e);
        }
    }

    /**
     * 获取缓存值
     *
     * @param key 缓存Key
     * @return 缓存值，不存在返回null
     */
    public Object get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            log.debug("Redis GET: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Redis GET失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 获取缓存值（泛型）
     *
     * @param key   缓存Key
     * @param clazz 值类型
     * @param <T>   泛型类型
     * @return 缓存值，不存在返回null
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        try {
            return (T) value;
        } catch (ClassCastException e) {
            log.error("Redis GET类型转换失败: key={}, targetType={}", key, clazz.getName(), e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存Key
     * @return 是否删除成功
     */
    public Boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("Redis DELETE: key={}, result={}", key, result);
            return result;
        } catch (Exception e) {
            log.error("Redis DELETE失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存Key集合
     * @return 删除的数量
     */
    public Long deleteKeys(Collection<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            log.debug("Redis DELETE KEYS: count={}", count);
            return count;
        } catch (Exception e) {
            log.error("Redis DELETE KEYS失败", e);
            return 0L;
        }
    }

    /**
     * 删除匹配的所有Key（慎用！生产环境建议异步执行）
     *
     * @param pattern 匹配模式（如：user:*）
     * @return 删除的数量
     */
    public Long deletePattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys == null || keys.isEmpty()) {
                return 0L;
            }
            Long count = redisTemplate.delete(keys);
            log.warn("Redis DELETE PATTERN: pattern={}, count={}", pattern, count);
            return count;
        } catch (Exception e) {
            log.error("Redis DELETE PATTERN失败: pattern={}", pattern, e);
            return 0L;
        }
    }

    /**
     * 判断Key是否存在
     *
     * @param key 缓存Key
     * @return 是否存在
     */
    public Boolean exists(String key) {
        try {
            Boolean result = redisTemplate.hasKey(key);
            log.debug("Redis EXISTS: key={}, result={}", key, result);
            return result;
        } catch (Exception e) {
            log.error("Redis EXISTS失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 设置过期时间
     *
     * @param key     缓存Key
     * @param timeout 过期时间（秒）
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout) {
        return expire(key, timeout, TimeUnit.SECONDS);
    }

    /**
     * 设置过期时间（带单位）
     *
     * @param key      缓存Key
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout, TimeUnit timeUnit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, timeUnit);
            log.debug("Redis EXPIRE: key={}, timeout={}{}",
                    key, timeout, timeUnit.name());
            return result;
        } catch (Exception e) {
            log.error("Redis EXPIRE失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 缓存Key
     * @return 过期时间（秒），-1表示永久有效，-2表示Key不存在
     */
    public Long getExpire(String key) {
        try {
            Long expire = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            log.debug("Redis GET EXPIRE: key={}, expire={}", key, expire);
            return expire;
        } catch (Exception e) {
            log.error("Redis GET EXPIRE失败: key={}", key, e);
            return -2L;
        }
    }

    // ========================================
    // Hash操作
    // ========================================

    /**
     * Hash设置单个字段
     *
     * @param key     缓存Key
     * @param hashKey Hash字段名
     * @param value   字段值
     */
    public void hSet(String key, String hashKey, Object value) {
        try {
            redisTemplate.opsForHash().put(key, hashKey, value);
            log.debug("Redis HSET: key={}, hashKey={}, value={}", key, hashKey, value);
        } catch (Exception e) {
            log.error("Redis HSET失败: key={}, hashKey={}", key, hashKey, e);
        }
    }

    /**
     * Hash获取单个字段
     *
     * @param key     缓存Key
     * @param hashKey Hash字段名
     * @return 字段值
     */
    public Object hGet(String key, String hashKey) {
        try {
            Object value = redisTemplate.opsForHash().get(key, hashKey);
            log.debug("Redis HGET: key={}, hashKey={}, value={}", key, hashKey, value);
            return value;
        } catch (Exception e) {
            log.error("Redis HGET失败: key={}, hashKey={}", key, hashKey, e);
            return null;
        }
    }

    /**
     * Hash批量设置
     *
     * @param key 缓存Key
     * @param map Hash映射
     */
    public void hSetAll(String key, Map<String, Object> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            log.debug("Redis HMSET: key={}, size={}", key, map.size());
        } catch (Exception e) {
            log.error("Redis HMSET失败: key={}", key, e);
        }
    }

    /**
     * Hash获取所有字段
     *
     * @param key 缓存Key
     * @return Hash映射
     */
    public Map<Object, Object> hGetAll(String key) {
        try {
            Map<Object, Object> map = redisTemplate.opsForHash().entries(key);
            log.debug("Redis HGETALL: key={}, size={}", key, map.size());
            return map;
        } catch (Exception e) {
            log.error("Redis HGETALL失败: key={}", key, e);
            return Collections.emptyMap();
        }
    }

    /**
     * Hash删除字段
     *
     * @param key      缓存Key
     * @param hashKeys Hash字段名（可变参数）
     * @return 删除的数量
     */
    public Long hDelete(String key, Object... hashKeys) {
        try {
            Long count = redisTemplate.opsForHash().delete(key, hashKeys);
            log.debug("Redis HDEL: key={}, count={}", key, count);
            return count;
        } catch (Exception e) {
            log.error("Redis HDEL失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * Hash判断字段是否存在
     *
     * @param key     缓存Key
     * @param hashKey Hash字段名
     * @return 是否存在
     */
    public Boolean hExists(String key, String hashKey) {
        try {
            Boolean result = redisTemplate.opsForHash().hasKey(key, hashKey);
            log.debug("Redis HEXISTS: key={}, hashKey={}, result={}", key, hashKey, result);
            return result;
        } catch (Exception e) {
            log.error("Redis HEXISTS失败: key={}, hashKey={}", key, hashKey, e);
            return false;
        }
    }

    // ========================================
    // List操作
    // ========================================

    /**
     * List从左侧插入
     *
     * @param key   缓存Key
     * @param value 值
     * @return List长度
     */
    public Long lPush(String key, Object value) {
        try {
            Long size = redisTemplate.opsForList().leftPush(key, value);
            log.debug("Redis LPUSH: key={}, size={}", key, size);
            return size;
        } catch (Exception e) {
            log.error("Redis LPUSH失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * List从右侧插入
     *
     * @param key   缓存Key
     * @param value 值
     * @return List长度
     */
    public Long rPush(String key, Object value) {
        try {
            Long size = redisTemplate.opsForList().rightPush(key, value);
            log.debug("Redis RPUSH: key={}, size={}", key, size);
            return size;
        } catch (Exception e) {
            log.error("Redis RPUSH失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * List从左侧弹出
     *
     * @param key 缓存Key
     * @return 弹出的值
     */
    public Object lPop(String key) {
        try {
            Object value = redisTemplate.opsForList().leftPop(key);
            log.debug("Redis LPOP: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Redis LPOP失败: key={}", key, e);
            return null;
        }
    }

    /**
     * List从右侧弹出
     *
     * @param key 缓存Key
     * @return 弹出的值
     */
    public Object rPop(String key) {
        try {
            Object value = redisTemplate.opsForList().rightPop(key);
            log.debug("Redis RPOP: key={}, value={}", key, value);
            return value;
        } catch (Exception e) {
            log.error("Redis RPOP失败: key={}", key, e);
            return null;
        }
    }

    /**
     * List获取指定范围
     *
     * @param key   缓存Key
     * @param start 开始索引（0开始）
     * @param end   结束索引（-1表示全部）
     * @return List
     */
    public List<Object> lRange(String key, long start, long end) {
        try {
            List<Object> list = redisTemplate.opsForList().range(key, start, end);
            log.debug("Redis LRANGE: key={}, start={}, end={}, size={}",
                    key, start, end, list != null ? list.size() : 0);
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            log.error("Redis LRANGE失败: key={}", key, e);
            return Collections.emptyList();
        }
    }

    // ========================================
    // Set操作
    // ========================================

    /**
     * Set添加元素
     *
     * @param key    缓存Key
     * @param values 值（可变参数）
     * @return 添加的数量
     */
    public Long sAdd(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            log.debug("Redis SADD: key={}, count={}", key, count);
            return count;
        } catch (Exception e) {
            log.error("Redis SADD失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * Set获取所有元素
     *
     * @param key 缓存Key
     * @return Set
     */
    public Set<Object> sMembers(String key) {
        try {
            Set<Object> set = redisTemplate.opsForSet().members(key);
            log.debug("Redis SMEMBERS: key={}, size={}", key, set != null ? set.size() : 0);
            return set != null ? set : Collections.emptySet();
        } catch (Exception e) {
            log.error("Redis SMEMBERS失败: key={}", key, e);
            return Collections.emptySet();
        }
    }

    /**
     * Set判断元素是否存在
     *
     * @param key   缓存Key
     * @param value 值
     * @return 是否存在
     */
    public Boolean sIsMember(String key, Object value) {
        try {
            Boolean result = redisTemplate.opsForSet().isMember(key, value);
            log.debug("Redis SISMEMBER: key={}, value={}, result={}", key, value, result);
            return result;
        } catch (Exception e) {
            log.error("Redis SISMEMBER失败: key={}", key, e);
            return false;
        }
    }

    /**
     * Set删除元素
     *
     * @param key    缓存Key
     * @param values 值（可变参数）
     * @return 删除的数量
     */
    public Long sRemove(String key, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().remove(key, values);
            log.debug("Redis SREM: key={}, count={}", key, count);
            return count;
        } catch (Exception e) {
            log.error("Redis SREM失败: key={}", key, e);
            return 0L;
        }
    }

    // ========================================
    // 计数器操作
    // ========================================

    /**
     * 自增（默认+1）
     *
     * @param key 缓存Key
     * @return 自增后的值
     */
    public Long increment(String key) {
        return increment(key, 1L);
    }

    /**
     * 自增（指定增量）
     *
     * @param key   缓存Key
     * @param delta 增量
     * @return 自增后的值
     */
    public Long increment(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            log.debug("Redis INCR: key={}, delta={}, result={}", key, delta, result);
            return result;
        } catch (Exception e) {
            log.error("Redis INCR失败: key={}", key, e);
            return 0L;
        }
    }

    /**
     * 自减（默认-1）
     *
     * @param key 缓存Key
     * @return 自减后的值
     */
    public Long decrement(String key) {
        return decrement(key, 1L);
    }

    /**
     * 自减（指定减量）
     *
     * @param key   缓存Key
     * @param delta 减量
     * @return 自减后的值
     */
    public Long decrement(String key, long delta) {
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            log.debug("Redis DECR: key={}, delta={}, result={}", key, delta, result);
            return result;
        } catch (Exception e) {
            log.error("Redis DECR失败: key={}", key, e);
            return 0L;
        }
    }

    // ========================================
    // 分布式锁（简单实现）
    // ========================================

    /**
     * 尝试获取分布式锁
     *
     * @param lockKey 锁Key
     * @param value   锁值（建议使用UUID，用于释放锁时验证）
     * @param timeout 锁超时时间（秒）
     * @return 是否获取成功
     */
    public Boolean tryLock(String lockKey, String value, long timeout) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, value, timeout, TimeUnit.SECONDS);
            log.debug("Redis LOCK: key={}, value={}, timeout={}, result={}",
                    lockKey, value, timeout, result);
            return result != null && result;
        } catch (Exception e) {
            log.error("Redis LOCK失败: key={}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     *
     * @param lockKey       锁Key
     * @param expectedValue 预期的锁值（用于验证是否是当前线程持有的锁）
     * @return 是否释放成功
     */
    public Boolean unlock(String lockKey, String expectedValue) {
        try {
            Object currentValue = redisTemplate.opsForValue().get(lockKey);
            if (expectedValue.equals(currentValue)) {
                Boolean result = redisTemplate.delete(lockKey);
                log.debug("Redis UNLOCK: key={}, result={}", lockKey, result);
                return result;
            } else {
                log.warn("Redis UNLOCK失败: 锁已被其他线程持有，key={}", lockKey);
                return false;
            }
        } catch (Exception e) {
            log.error("Redis UNLOCK失败: key={}", lockKey, e);
            return false;
        }
    }

    // ========================================
    // 批量操作
    // ========================================

    /**
     * 批量设置
     *
     * @param map Key-Value映射
     */
    public void multiSet(Map<String, Object> map) {
        try {
            redisTemplate.opsForValue().multiSet(map);
            log.debug("Redis MSET: size={}", map.size());
        } catch (Exception e) {
            log.error("Redis MSET失败", e);
        }
    }

    /**
     * 批量获取
     *
     * @param keys Key集合
     * @return 值列表
     */
    public List<Object> multiGet(Collection<String> keys) {
        try {
            List<Object> values = redisTemplate.opsForValue().multiGet(keys);
            log.debug("Redis MGET: keys size={}, values size={}",
                    keys.size(), values != null ? values.size() : 0);
            return values != null ? values : Collections.emptyList();
        } catch (Exception e) {
            log.error("Redis MGET失败", e);
            return Collections.emptyList();
        }
    }
}
