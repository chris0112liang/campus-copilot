package com.smartcampus.card.config;

import com.smartcampus.common.core.interceptor.CustomDataPermissionInterceptor;
import com.smartcampus.common.infrastructure.outbox.OutboxPublisher;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.mockito.Mockito.mock;

/**
 * 测试配置类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 测试环境专用配置，提供测试所需的Mock Bean
 */
@TestConfiguration
public class TestConfig {

    /**
     * 提供CustomDataPermissionInterceptor的Mock实现用于测试
     * 解决MybatisPlusConfig依赖问题
     */
    @Bean
    @Primary
    public CustomDataPermissionInterceptor customDataPermissionInterceptor() {
        return mock(CustomDataPermissionInterceptor.class);
    }

    /**
     * 提供OutboxPublisher的Mock实现用于测试
     */
    @Bean
    @Primary
    public OutboxPublisher outboxPublisher() {
        return mock(OutboxPublisher.class);
    }

    /**
     * 提供RedissonClient的Mock实现用于测试
     */
    @Bean
    @Primary
    public RedissonClient redissonClient() {
        return mock(RedissonClient.class);
    }

    /**
     * 提供JavaMailSender的Mock实现用于测试
     */
    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        return mock(JavaMailSender.class);
    }

    /**
     * 提供RedisTemplate的Mock实现用于测试
     */
    @Bean
    @Primary
    @SuppressWarnings("unchecked")
    public RedisTemplate<String, Object> redisTemplate() {
        return mock(RedisTemplate.class);
    }

    /**
     * 提供RedisConnectionFactory的Mock实现用于测试
     */
    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory() {
        return mock(RedisConnectionFactory.class);
    }
}