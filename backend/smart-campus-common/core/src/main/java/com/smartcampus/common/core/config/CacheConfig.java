package com.smartcampus.common.core.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Redis缓存配置类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 配置Spring Cache使用Redis作为缓存管理器，支持多级缓存策略
 */
@Configuration
@EnableCaching
@ConditionalOnClass(RedisConnectionFactory.class)
@ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis", matchIfMissing = false)
public class CacheConfig implements CachingConfigurer {

    /**
     * 配置缓存管理器
     *
     * @param connectionFactory Redis连接工厂
     * @return CacheManager 缓存管理器
     */
    @Bean
    @ConditionalOnClass(RedisConnectionFactory.class)
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 配置Jackson序列化器
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance,
            ObjectMapper.DefaultTyping.NON_FINAL
        );

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);

        // 配置默认缓存策略
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMinutes(30))  // 默认过期时间30分钟
            .serializeKeysWith(RedisSerializationContext.SerializationPair
                .fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(RedisSerializationContext.SerializationPair
                .fromSerializer(jsonSerializer))
            .disableCachingNullValues()  // 不缓存null值
            .computePrefixWith(cacheName -> "smart-campus:" + cacheName + ":");  // 缓存前缀

        // 配置特定缓存的过期时间
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        // 用户信息缓存 - 60分钟
        cacheConfigurations.put("userCache",
            defaultConfig.entryTtl(Duration.ofMinutes(60)));

        // 用户详情缓存 - 60分钟
        cacheConfigurations.put("userDetailsCache",
            defaultConfig.entryTtl(Duration.ofMinutes(60)));

        // 权限信息缓存 - 30分钟
        cacheConfigurations.put("permissionCache",
            defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 角色信息缓存 - 30分钟
        cacheConfigurations.put("roleCache",
            defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 菜单信息缓存 - 30分钟
        cacheConfigurations.put("menuCache",
            defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 字典数据缓存 - 24小时
        cacheConfigurations.put("dictCache",
            defaultConfig.entryTtl(Duration.ofHours(24)));

        // 字典类型缓存 - 24小时
        cacheConfigurations.put("dictTypeCache",
            defaultConfig.entryTtl(Duration.ofHours(24)));

        // 系统配置缓存 - 24小时
        cacheConfigurations.put("configCache",
            defaultConfig.entryTtl(Duration.ofHours(24)));

        // 课程信息缓存 - 2小时
        cacheConfigurations.put("courseCache",
            defaultConfig.entryTtl(Duration.ofHours(2)));

        // 班级信息缓存 - 12小时
        cacheConfigurations.put("classCache",
            defaultConfig.entryTtl(Duration.ofHours(12)));

        // 专业信息缓存 - 12小时
        cacheConfigurations.put("majorCache",
            defaultConfig.entryTtl(Duration.ofHours(12)));

        // 宿舍楼信息缓存 - 24小时
        cacheConfigurations.put("buildingCache",
            defaultConfig.entryTtl(Duration.ofHours(24)));

        // 文件信息缓存 - 1小时
        cacheConfigurations.put("fileCache",
            defaultConfig.entryTtl(Duration.ofHours(1)));

        // 通知公告缓存 - 10分钟
        cacheConfigurations.put("noticeCache",
            defaultConfig.entryTtl(Duration.ofMinutes(10)));

        // AI模型配置缓存 - 6小时
        cacheConfigurations.put("aiModelCache",
            defaultConfig.entryTtl(Duration.ofHours(6)));

        // 构建缓存管理器
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(defaultConfig)  // 设置默认配置
            .withInitialCacheConfigurations(cacheConfigurations)  // 设置特定缓存配置
            .transactionAware()  // 启用事务支持
            .build();
    }

    /**
     * 自定义缓存Key生成器
     * 格式：className:methodName:params
     *
     * @return KeyGenerator 缓存Key生成器
     */
    @Bean
    @Override
    public KeyGenerator keyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(target.getClass().getSimpleName());  // 类名
            sb.append(":");
            sb.append(method.getName());  // 方法名
            sb.append(":");
            // 参数值
            if (params.length > 0) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] != null) {
                        sb.append(params[i].toString());
                        if (i < params.length - 1) {
                            sb.append("-");
                        }
                    }
                }
            } else {
                sb.append("noparams");
            }
            return sb.toString();
        };
    }
}