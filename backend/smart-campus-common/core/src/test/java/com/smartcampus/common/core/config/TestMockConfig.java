package com.smartcampus.common.core.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;
import org.springframework.web.client.RestTemplate;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 测试环境Mock配置
 *
 * @author BaSui
 * @date 2025-10-19
 * @description 为测试环境提供必要的Mock Bean
 */
@TestConfiguration
public class TestMockConfig {

    /**
     * 模拟Redis存储（内存Map）
     */
    private static final Map<String, String> REDIS_STORE = new ConcurrentHashMap<>();
    private static final Map<String, Long> REDIS_EXPIRE = new ConcurrentHashMap<>();

    /**
     * Mock RedisConnectionFactory
     */
    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory() {
        return mock(RedisConnectionFactory.class);
    }

    /**
     * Mock StringRedisTemplate with in-memory storage
     */
    @Bean
    @Primary
    @SuppressWarnings("unchecked")
    public StringRedisTemplate stringRedisTemplate() {
        StringRedisTemplate template = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        
        when(template.opsForValue()).thenReturn(valueOps);
        
        // Mock get
        when(valueOps.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            // Check expiry
            Long expireTime = REDIS_EXPIRE.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                REDIS_STORE.remove(key);
                REDIS_EXPIRE.remove(key);
                return null;
            }
            return REDIS_STORE.get(key);
        });
        
        // Mock set
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            REDIS_STORE.put(key, value);
            return null;
        }).when(valueOps).set(anyString(), anyString());
        
        // Mock set with timeout
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            long timeout = invocation.getArgument(2, Number.class).longValue();
            TimeUnit unit = invocation.getArgument(3);
            REDIS_STORE.put(key, value);
            REDIS_EXPIRE.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
            return null;
        }).when(valueOps).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
        
        // Mock setIfAbsent (important for distributed lock)
        when(valueOps.setIfAbsent(anyString(), anyString(), anyLong(), any(TimeUnit.class)))
            .thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                String value = invocation.getArgument(1);
                long timeout = invocation.getArgument(2, Number.class).longValue();
                TimeUnit unit = invocation.getArgument(3);
                
                // Check expiry first
                Long expireTime = REDIS_EXPIRE.get(key);
                if (expireTime != null && System.currentTimeMillis() > expireTime) {
                    REDIS_STORE.remove(key);
                    REDIS_EXPIRE.remove(key);
                }
                
                // SET NX logic
                if (!REDIS_STORE.containsKey(key)) {
                    REDIS_STORE.put(key, value);
                    REDIS_EXPIRE.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
                    return true;
                }
                return false;
            });
        
        // Mock delete
        when(template.delete(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            boolean existed = REDIS_STORE.remove(key) != null;
            REDIS_EXPIRE.remove(key);
            return existed;
        });
        
        // Mock Lua script execution (for unlock)
        when(template.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenAnswer(invocation -> {
            List<String> keys = invocation.getArgument(1, List.class);
            Object[] args = invocation.getArgument(2);
            
            if (keys != null && !keys.isEmpty() && args != null && args.length > 0) {
                String key = keys.get(0);
                String expectedValue = args[0].toString();
                String actualValue = REDIS_STORE.get(key);
                
                // Lua script logic: if value matches, delete key
                if (expectedValue.equals(actualValue)) {
                    REDIS_STORE.remove(key);
                    REDIS_EXPIRE.remove(key);
                    return 1L; // success
                }
            }
            return 0L; // failed
        });
        
        // Also mock execute with varargs
        when(template.execute(any(RedisScript.class), anyList(), anyString())).thenAnswer(invocation -> {
            List<String> keys = invocation.getArgument(1, List.class);
            String expectedValue = invocation.getArgument(2);
            
            if (keys != null && !keys.isEmpty()) {
                String key = keys.get(0);
                String actualValue = REDIS_STORE.get(key);
                
                // Lua script logic: if value matches, delete key
                if (expectedValue.equals(actualValue)) {
                    REDIS_STORE.remove(key);
                    REDIS_EXPIRE.remove(key);
                    return 1L; // success
                }
            }
            return 0L; // failed
        });
        
        // Mock hasKey
        when(template.hasKey(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            // Check expiry first
            Long expireTime = REDIS_EXPIRE.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                REDIS_STORE.remove(key);
                REDIS_EXPIRE.remove(key);
                return false;
            }
            return REDIS_STORE.containsKey(key);
        });
        
        // Mock getExpire
        when(template.getExpire(anyString(), any(TimeUnit.class))).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            TimeUnit unit = invocation.getArgument(1);
            Long expireTime = REDIS_EXPIRE.get(key);
            if (expireTime == null) {
                return -2L; // key doesn't exist
            }
            long remainingMs = expireTime - System.currentTimeMillis();
            if (remainingMs <= 0) {
                REDIS_STORE.remove(key);
                REDIS_EXPIRE.remove(key);
                return -2L;
            }
            return unit.convert(remainingMs, TimeUnit.MILLISECONDS);
        });
        
        return template;
    }

    /**
     * Mock JavaMailSender
     */
    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        JavaMailSender sender = mock(JavaMailSender.class);
        
        // Mock MimeMessage
        MimeMessage mimeMessage = new MimeMessage((Session) null);
        when(sender.createMimeMessage()).thenReturn(mimeMessage);
        
        // Mock send方法
        doNothing().when(sender).send(any(MimeMessage.class));
        doNothing().when(sender).send(any(MimeMessagePreparator.class));
        
        return sender;
    }

    /**
     * Mock RestTemplate for alert services (DingTalk, Wechat)
     * @Primary 确保测试环境优先使用此 Mock Bean，覆盖 HttpClientConfig 中的真实 Bean
     */
    @Bean(name = "alertRestTemplate")
    @Primary
    public RestTemplate alertRestTemplate() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        
        // Mock postForObject - 模拟成功响应
        Map<String, Object> successResponse = Map.of("errcode", 0, "errmsg", "ok");
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class)))
            .thenReturn(successResponse);
        
        return restTemplate;
    }

    /**
     * Mock RedissonClient for distributed lock testing
     * @Primary 确保测试环境优先使用此 Mock Bean，覆盖 RedissonConfig 中的真实 Bean
     */
    @Bean
    @Primary
    public RedissonClient redissonClient() throws InterruptedException {
        RedissonClient client = mock(RedissonClient.class);

        // Mock distributed lock
        RLock lock = mock(RLock.class);
        when(client.getLock(anyString())).thenReturn(lock);

        // Mock lock operations (with InterruptedException handling)
        when(lock.tryLock(anyLong(), anyLong(), any(TimeUnit.class))).thenAnswer(invocation -> true);
        when(lock.tryLock(anyLong(), any(TimeUnit.class))).thenAnswer(invocation -> true);
        when(lock.tryLock()).thenReturn(true);
        doNothing().when(lock).lock();
        doNothing().when(lock).lock(anyLong(), any(TimeUnit.class));
        doNothing().when(lock).unlock();
        when(lock.isLocked()).thenReturn(true);
        when(lock.isHeldByCurrentThread()).thenReturn(true);

        return client;
    }

    /**
     * Mock CircuitBreaker for Resilience4j
     * Used by RedisIdempotentKeyStore and other components
     */
    @Bean
    @Primary
    public CircuitBreaker circuitBreaker() {
        // 创建一个简单的CircuitBreaker配置（测试环境总是通过）
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(10)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMillis(1000))
                .permittedNumberOfCallsInHalfOpenState(5)
                .build();
        
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        return registry.circuitBreaker("testCircuitBreaker");
    }
}
