package com.smartcampus.auth.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.cache.CacheManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

@Configuration
@Slf4j
@RequiredArgsConstructor
@ConditionalOnBean(RedisConnectionFactory.class)
@ConditionalOnProperty(name = "app.redis.cache-sync.enabled", havingValue = "true", matchIfMissing = true)
public class RedisCacheSyncConfig {

    public static final String CACHE_EVICT_TOPIC = "smartcampus:cache:evict";

    private final CacheManager cacheManager;

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener((message, pattern) -> {
            String payload = message.toString();
            evict("gateway:apiKey");
            evict("gateway:ratelimit:scope");
            evict("gateway:ratelimit:list");
            log.info("[CacheSync] evicted by message: {}", payload);
        }, new ChannelTopic(CACHE_EVICT_TOPIC));
        return container;
    }

    private void evict(String name) {
        try {
            var c = cacheManager.getCache(name);
            if (c != null) c.clear();
        } catch (Exception ignore) {}
    }

    @Bean
    public CacheSyncPublisher cacheSyncPublisher(StringRedisTemplate template) {
        return new CacheSyncPublisher(template);
    }

    public static class CacheSyncPublisher {
        private final StringRedisTemplate template;
        public CacheSyncPublisher(StringRedisTemplate template) { this.template = template; }
        public void publishEvict(String reason) { template.convertAndSend(CACHE_EVICT_TOPIC, reason); }
    }
}
