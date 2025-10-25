package com.smartcampus.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Redis 测试配置
 * 
 * <p>提供 Mock Redis Beans，使用共享的内存 Map 模拟 Redis 缓存行为
 * RedisTemplate<String, String> 和 RedisTemplate<String, Object> 共享同一个缓存
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Configuration
public class RedisTestConfig {
    
    /**
     * 共享的缓存 Map，模拟 Redis 存储
     * 艹，必须共享！SystemConfigService 使用 RedisTemplate<String, String> 写入
     * SystemConfigVersionService 使用 RedisTemplate<String, Object> 删除
     */
    private static final Map<String, String> SHARED_CACHE = new ConcurrentHashMap<>();
    
    /**
     * Mock RedisTemplate<String, String> for SystemConfigService
     * 艹，SystemConfigService 使用 RedisTemplate<String, String> 来缓存配置
     */
    @Bean
    @Primary
    public RedisTemplate<String, String> stringRedisTemplate() {
        // 使用共享的内存Map
        Map<String, String> cache = SHARED_CACHE;
        
        // Mock RedisTemplate
        @SuppressWarnings("unchecked")
        RedisTemplate<String, String> template = mock(RedisTemplate.class);
        
        // Mock ValueOperations
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        
        // Mock opsForValue() 返回 ValueOperations
        when(template.opsForValue()).thenReturn(valueOps);
        
        // Mock get() - 从内存Map读取
        when(valueOps.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return cache.get(key);
        });
        
        // Mock set(key, value) - 写入内存Map
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            cache.put(key, value);
            return null;
        }).when(valueOps).set(anyString(), anyString());
        
        // Mock set(key, value, timeout) - 写入内存Map（忽略过期时间）
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            cache.put(key, value);
            return null;
        }).when(valueOps).set(anyString(), anyString(), any(Duration.class));
        
        // Mock delete() - 从内存Map删除
        when(template.delete(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return cache.remove(key) != null;
        });
        
        return template;
    }
    
    /**
     * Mock RedisTemplate<String, Object> for SystemConfigVersionService
     * 艹，SystemConfigVersionService 使用 RedisTemplate<String, Object> 来删除缓存
     * 必须共享同一个 Map，否则删除不生效！
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        // 使用共享的内存Map
        Map<String, String> cache = SHARED_CACHE;
        
        // Mock RedisTemplate
        @SuppressWarnings("unchecked")
        RedisTemplate<String, Object> template = mock(RedisTemplate.class);
        
        // Mock delete() - 从共享Map删除
        when(template.delete(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return cache.remove(key) != null;
        });
        
        return template;
    }
}
