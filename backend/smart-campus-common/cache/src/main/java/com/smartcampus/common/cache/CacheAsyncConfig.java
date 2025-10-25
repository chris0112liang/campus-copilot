package com.smartcampus.common.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 缓存异步执行器
 */
@Configuration
@RequiredArgsConstructor
public class CacheAsyncConfig {

    private final CacheGovernanceProperties properties;

    @Bean(name = "cacheRefreshExecutor")
    @ConditionalOnMissingBean(name = "cacheRefreshExecutor")
    public ThreadPoolTaskExecutor cacheRefreshExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("cache-refresh-");
        executor.setCorePoolSize(Math.max(2, properties.getRefreshConcurrency()));
        executor.setMaxPoolSize(Math.max(4, properties.getRefreshConcurrency() * 2));
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setAllowCoreThreadTimeOut(true);
        executor.initialize();
        return executor;
    }
}
