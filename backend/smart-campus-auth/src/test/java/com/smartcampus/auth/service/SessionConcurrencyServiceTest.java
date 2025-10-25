package com.smartcampus.auth.service;

import com.smartcampus.auth.service.impl.SessionConcurrencyServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 会话并发控制服务测试类
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
class SessionConcurrencyServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ZSetOperations<String, String> zSetOperations;

    private SessionConcurrencyService sessionConcurrencyService;

    private static final Long TEST_USER_ID = 1001L;
    private static final String TEST_TOKEN_1 = "test.token.1";
    private static final String TEST_TOKEN_2 = "test.token.2";
    private static final String TEST_TOKEN_3 = "test.token.3";

    @BeforeEach
    public void setUp() {
        lenient().when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
        sessionConcurrencyService = new SessionConcurrencyServiceImpl(redisTemplate);
        // 设置最大并发数为2
        ReflectionTestUtils.setField(sessionConcurrencyService, "maxConcurrentSessions", 2);
    }

    @AfterEach
    void tearDown() {
        reset(redisTemplate, zSetOperations);
    }

    @Test
    void testRegisterSession_Success() {
        // Given: 注册第一个会话
        when(zSetOperations.range(anyString(), eq(0L), eq(-1L))).thenReturn(new LinkedHashSet<>());
        when(zSetOperations.add(anyString(), eq(TEST_TOKEN_1), anyDouble())).thenReturn(true);

        // When
        String kickedToken = sessionConcurrencyService.registerSession(TEST_USER_ID, TEST_TOKEN_1);

        // Then: 验证会话已注册，没有被踢出的Token
        assertThat(kickedToken).isNull();
        verify(zSetOperations).add(anyString(), eq(TEST_TOKEN_1), anyDouble());
        verify(redisTemplate).expire(anyString(), any());
    }

    @Test
    void testRegisterSession_MultipleDevices() {
        // Given: 允许最多2个并发会话，第一个会话已存在
        Set<String> existingSessions = new LinkedHashSet<>();
        existingSessions.add(TEST_TOKEN_1);
        when(zSetOperations.range(anyString(), eq(0L), eq(-1L))).thenReturn(existingSessions);
        when(zSetOperations.add(anyString(), eq(TEST_TOKEN_2), anyDouble())).thenReturn(true);

        // When: 注册第2个会话
        String kickedToken = sessionConcurrencyService.registerSession(TEST_USER_ID, TEST_TOKEN_2);

        // Then: 没有被踢出的Token（未超过限制）
        assertThat(kickedToken).isNull();
        verify(zSetOperations).add(anyString(), eq(TEST_TOKEN_2), anyDouble());
    }

    @Test
    void testRegisterSession_ExceedLimit_ShouldKickOldest() throws InterruptedException {
        // Given: 已有2个会话（最大限制）
        Set<String> existingSessions = new LinkedHashSet<>();
        existingSessions.add(TEST_TOKEN_1);
        existingSessions.add(TEST_TOKEN_2);
        
        Set<String> oldestSession = new LinkedHashSet<>();
        oldestSession.add(TEST_TOKEN_1);
        
        when(zSetOperations.range(anyString(), eq(0L), eq(-1L))).thenReturn(existingSessions);
        when(zSetOperations.range(anyString(), eq(0L), eq(0L))).thenReturn(oldestSession);
        when(zSetOperations.remove(anyString(), eq(TEST_TOKEN_1))).thenReturn(1L);
        when(zSetOperations.add(anyString(), eq(TEST_TOKEN_3), anyDouble())).thenReturn(true);

        // When: 注册第3个会话（超过限制）
        String kickedToken = sessionConcurrencyService.registerSession(TEST_USER_ID, TEST_TOKEN_3);

        // Then: 最早的会话应该被踢出
        assertThat(kickedToken).isEqualTo(TEST_TOKEN_1);
        verify(zSetOperations).remove(anyString(), eq(TEST_TOKEN_1));
        verify(zSetOperations).add(anyString(), eq(TEST_TOKEN_3), anyDouble());
    }

    @Test
    void testIsSessionValid_ActiveSession() {
        // Given: 会话存在
        when(zSetOperations.score(anyString(), eq(TEST_TOKEN_1))).thenReturn(System.currentTimeMillis() * 1.0);

        // When & Then: 验证会话有效
        assertThat(sessionConcurrencyService.isSessionValid(TEST_USER_ID, TEST_TOKEN_1)).isTrue();
    }

    @Test
    void testIsSessionValid_InvalidSession() {
        // Given: 会话不存在
        when(zSetOperations.score(anyString(), eq("invalid.token"))).thenReturn(null);

        // When & Then: 未注册的Token应该无效
        assertThat(sessionConcurrencyService.isSessionValid(TEST_USER_ID, "invalid.token")).isFalse();
    }

    @Test
    void testIsSessionValid_NoSessions() {
        // Given: 没有注册任何会话
        when(zSetOperations.score(anyString(), eq(TEST_TOKEN_1))).thenReturn(null);

        // When & Then: 任何Token都应该无效
        assertThat(sessionConcurrencyService.isSessionValid(TEST_USER_ID, TEST_TOKEN_1)).isFalse();
    }

    @Test
    void testRevokeSession_Success() {
        // Given
        when(zSetOperations.remove(anyString(), eq(TEST_TOKEN_1))).thenReturn(1L);

        // When: 撤销第一个会话
        sessionConcurrencyService.revokeSession(TEST_USER_ID, TEST_TOKEN_1);

        // Then: 验证调用了remove方法
        verify(zSetOperations).remove(anyString(), eq(TEST_TOKEN_1));
    }

    @Test
    void testRevokeAllSessions_Success() {
        // Given
        when(redisTemplate.delete(anyString())).thenReturn(true);

        // When: 撤销所有会话
        sessionConcurrencyService.revokeAllSessions(TEST_USER_ID);

        // Then: 验证调用了delete方法
        verify(redisTemplate).delete(anyString());
    }

    @Test
    void testGetUserSessions_EmptyList() {
        // Given: 没有注册任何会话
        when(zSetOperations.range(anyString(), eq(0L), eq(-1L))).thenReturn(null);

        // When & Then: 应该返回空列表
        List<String> sessions = sessionConcurrencyService.getUserSessions(TEST_USER_ID);
        assertThat(sessions).isEmpty();
    }

    @Test
    void testGetActiveSessionCount() {
        // Given
        when(zSetOperations.size(anyString())).thenReturn(2L);

        // When & Then: 应该返回2个活跃会话
        assertThat(sessionConcurrencyService.getActiveSessionCount(TEST_USER_ID)).isEqualTo(2);
    }

    @Test
    void testGetMaxConcurrentSessions() {
        // When & Then: 默认最大并发数应该是2
        assertThat(sessionConcurrencyService.getMaxConcurrentSessions()).isEqualTo(2);
    }
}
