package com.smartcampus.auth.service;

import com.smartcampus.common.util.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;

/**
 * 统一Token黑名单服务测试
 * 
 * <p>覆盖JWT和OAuth2两种模式</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Token黑名单服务测试")
@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceTest {

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private TokenBlacklistService tokenBlacklistService;

    private Map<String, String> storage;

    @BeforeEach
    public void setUp() {
        storage = new ConcurrentHashMap<>();
        lenient().when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            storage.put(key, value);
            return null;
        }).when(valueOperations).set(anyString(), anyString(), any(Duration.class));
        lenient().when(stringRedisTemplate.hasKey(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return storage.containsKey(key);
        });
        lenient().when(stringRedisTemplate.delete(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return storage.remove(key) != null;
        });
        tokenBlacklistService = new TokenBlacklistService(stringRedisTemplate);
    }

    // ========== JWT模式测试 (自动提取过期时间) ==========

    @Test
    @DisplayName("JWT模式: 添加Token到黑名单")
    void addJWT_Success() {
        String token = JwtUtil.generateToken(1L, "testuser", Duration.ofMinutes(15).toMillis());
        tokenBlacklistService.add(token);
        assertTrue(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("JWT模式: 检查Token不存在")
    void containsJWT_NotExists() {
        String token = JwtUtil.generateToken(1L, "testuser", Duration.ofMinutes(15).toMillis());
        assertFalse(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("JWT模式: 添加空Token不生效")
    void addJWT_EmptyIgnored() {
        tokenBlacklistService.add("");
        assertFalse(tokenBlacklistService.contains(""));
    }

    @Test
    @DisplayName("JWT模式: 无效Token不会被加入黑名单")
    void addJWT_InvalidTokenIgnored() {
        String invalidToken = "invalid-jwt-token";
        tokenBlacklistService.add(invalidToken);
        assertFalse(tokenBlacklistService.contains(invalidToken));
    }

    // ========== OAuth2模式测试 (显式TTL) ==========

    @Test
    @DisplayName("OAuth2模式: 添加Token到黑名单(显式TTL)")
    void addOAuth2_WithTTL_Success() {
        String token = "oauth2-access-token-12345";
        Duration ttl = Duration.ofMinutes(15);
        
        tokenBlacklistService.add(token, ttl);
        
        assertTrue(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("OAuth2模式: TTL为null不生效")
    void addOAuth2_NullTTL_Ignored() {
        String token = "oauth2-token";
        
        tokenBlacklistService.add(token, null);
        
        assertFalse(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("OAuth2模式: TTL为负数不生效")
    void addOAuth2_NegativeTTL_Ignored() {
        String token = "oauth2-token";
        
        tokenBlacklistService.add(token, Duration.ofSeconds(-1));
        
        assertFalse(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("OAuth2模式: TTL为零不生效")
    void addOAuth2_ZeroTTL_Ignored() {
        String token = "oauth2-token";
        
        tokenBlacklistService.add(token, Duration.ZERO);
        
        assertFalse(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("OAuth2模式: 空Token不生效")
    void addOAuth2_EmptyToken_Ignored() {
        tokenBlacklistService.add("", Duration.ofMinutes(15));
        
        assertFalse(tokenBlacklistService.contains(""));
    }

    // ========== remove方法测试 ==========

    @Test
    @DisplayName("移除Token成功")
    void remove_Success() {
        String token = "test-token-to-remove";
        tokenBlacklistService.add(token, Duration.ofMinutes(10));
        assertTrue(tokenBlacklistService.contains(token));
        
        boolean removed = tokenBlacklistService.remove(token);
        
        assertTrue(removed);
        assertFalse(tokenBlacklistService.contains(token));
    }

    @Test
    @DisplayName("移除不存在的Token返回false")
    void remove_NotExists_ReturnsFalse() {
        boolean removed = tokenBlacklistService.remove("non-existent-token");
        
        assertFalse(removed);
    }

    @Test
    @DisplayName("移除空Token返回false")
    void remove_EmptyToken_ReturnsFalse() {
        boolean removed = tokenBlacklistService.remove("");
        
        assertFalse(removed);
    }

    @Test
    @DisplayName("移除null Token返回false")
    void remove_NullToken_ReturnsFalse() {
        boolean removed = tokenBlacklistService.remove(null);
        
        assertFalse(removed);
    }

    // ========== 综合场景测试 ==========

    @Test
    @DisplayName("综合场景: JWT和OAuth2 Token可以共存")
    void mixedMode_JWTAndOAuth2_BothWork() {
        // JWT Token
        String jwtToken = JwtUtil.generateToken(1L, "user1", Duration.ofMinutes(15).toMillis());
        tokenBlacklistService.add(jwtToken);
        
        // OAuth2 Token
        String oauth2Token = "oauth2-token-abc123";
        tokenBlacklistService.add(oauth2Token, Duration.ofMinutes(10));
        
        // 两者都应该在黑名单中
        assertTrue(tokenBlacklistService.contains(jwtToken));
        assertTrue(tokenBlacklistService.contains(oauth2Token));
        
        // 移除JWT Token不影响OAuth2 Token
        tokenBlacklistService.remove(jwtToken);
        assertFalse(tokenBlacklistService.contains(jwtToken));
        assertTrue(tokenBlacklistService.contains(oauth2Token));
    }
}
