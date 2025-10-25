package com.smartcampus.common.cache;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 缓存治理配置
 */
@Configuration
@EnableConfigurationProperties(CacheGovernanceProperties.class)
@RequiredArgsConstructor
public class CacheGovernanceConfig {

    private final CacheGovernanceProperties properties;

    @Bean
    public CircuitBreaker cacheRedisCircuitBreaker(CircuitBreakerRegistry registry) {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
            .failureRateThreshold(50)
            .slidingWindowSize(20)
            .minimumNumberOfCalls(10)
            .waitDurationInOpenState(properties.getCircuitOpenDuration())
            .permittedNumberOfCallsInHalfOpenState(5)
            .build();
        return registry.circuitBreaker("cache-redis", config);
    }

    @Bean
    @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.ofDefaults();
    }
}
