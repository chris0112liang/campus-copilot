package com.smartcampus.integration.config;

import org.mockito.Mockito;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/**
 * Integration模块测试配置
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 提供测试所需的Mock Bean配置（禁用Redis和外部API）
 */
@TestConfiguration
public class IntegrationTestConfig {
    
    /**
     * Mock RedissonClient Bean
     * 测试环境不需要真实Redis连接
     */
    @Bean
    @Primary
    public RedissonClient redissonClient() {
        return Mockito.mock(RedissonClient.class);
    }
}
