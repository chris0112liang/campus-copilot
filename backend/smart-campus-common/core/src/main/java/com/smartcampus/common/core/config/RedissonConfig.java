package com.smartcampus.common.core.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson配置类 - 分布式锁与限流
 *
 * <p>提供RedissonClient Bean，用于：</p>
 * <ul>
 *   <li>分布式锁：RLock lock = redisson.getLock("key")</li>
 *   <li>限流器：RRateLimiter limiter = redisson.getRateLimiter("key")</li>
 *   <li>分布式集合：RMap、RList、RSet等</li>
 * </ul>
 *
 * <h3>配置示例（application.yml）：</h3>
 * <pre>
 * spring:
 *   redis:
 *     host: localhost
 *     port: 6379
 *     database: 0
 *     password: ''
 *     timeout: 3000ms
 * </pre>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Configuration
public class RedissonConfig {

    @Value("${REDIS_HOST:localhost}")
    private String redisHost;

    @Value("${REDIS_PORT:6379}")
    private Integer redisPort;

    @Value("${REDIS_DATABASE:0}")
    private Integer redisDatabase;

    @Value("${REDIS_PASSWORD:}")
    private String redisPassword;

    @Value("${REDIS_TIMEOUT:3000}")
    private Integer timeout;

    /**
     * 创建RedissonClient Bean
     *
     * <p>使用单节点Redis配置</p>
     *
     * @return RedissonClient实例
     */
    @Bean(destroyMethod = "shutdown")
    @ConditionalOnMissingBean(RedissonClient.class)
    public RedissonClient redissonClient() {
        Config config = new Config();

        // 单节点模式
        String address = "redis://" + redisHost + ":" + redisPort;
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(redisDatabase)
                .setPassword(redisPassword.isEmpty() ? null : redisPassword)
                .setTimeout(timeout)
                .setConnectionPoolSize(64)
                .setConnectionMinimumIdleSize(10)
                .setConnectTimeout(3000)
                .setRetryAttempts(3)
                .setRetryInterval(1500);

        return Redisson.create(config);
    }
}
