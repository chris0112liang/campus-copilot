package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.interceptor.LoginRateLimiter;
import com.smartcampus.auth.service.RefreshTokenService;
import com.smartcampus.auth.service.TokenBlacklistService;
import com.smartcampus.auth.vo.LoginResponse;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthServiceImpl 单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 认证服务实现类的单元测试,覆盖登录验证、账户锁定、验证码校验等核心逻辑
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务测试")
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @Mock
    private LoginRateLimiter loginRateLimiter;

    @Mock
    private com.smartcampus.auth.service.SessionConcurrencyService sessionConcurrencyService;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private LoginRequest testLoginRequest;

    @BeforeEach
    public void setUp() {
        // 准备测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        // BCrypt加密后的"password123" - 使用Hutool BCrypt生成的正确哈希
        testUser.setPassword("$2a$10$Gd9EgLylzKnlB/WkglmGtOKv4sUJw1LR69P0jXkbiG.VNEznCcWMa");
        testUser.setRealName("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);
        testUser.setLoginFailCount(0);

        // 准备登录请求
        testLoginRequest = new LoginRequest();
        testLoginRequest.setUsername("testuser");
        testLoginRequest.setPassword("password123");
        testLoginRequest.setIp("192.168.1.1");

        // Mock Redis操作 - 使用lenient避免UnnecessaryStubbing警告
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // Mock LoginRateLimiter - 默认行为
        lenient().when(loginRateLimiter.isIpBlacklisted(anyString())).thenReturn(false);
        lenient().when(loginRateLimiter.isBlocked(anyString(), anyString())).thenReturn(false);
        lenient().when(loginRateLimiter.getRemainingAttempts(anyString())).thenReturn(5);
        lenient().doNothing().when(loginRateLimiter).recordFailedAttempt(anyString(), anyString());
        lenient().doNothing().when(loginRateLimiter).clearFailedAttempts(anyString(), anyString());
        lenient().when(loginRateLimiter.getLockRemainingTime(anyString())).thenReturn(900L);
        lenient().when(refreshTokenService.create(anyLong(), anyString())).thenAnswer(invocation ->
                new RefreshTokenService.RefreshToken("refresh-token-value", Instant.now().plus(Duration.ofDays(7))));
        
        // Mock SessionConcurrencyService - 默认不踢出任何设备
        lenient().when(sessionConcurrencyService.registerSession(anyLong(), anyString())).thenReturn(null);
        lenient().doNothing().when(sessionConcurrencyService).revokeSession(anyLong(), anyString());
    }

    // ==================== 登录成功场景 ====================

    @Test
    @DisplayName("登录成功 - 正常场景(失败次数小于3,无需验证码)")
    void login_Success() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // Act
        LoginResponse response = authService.login(testLoginRequest);

        // Assert
        assertNotNull(response, "登录响应不应为null");
        assertNotNull(response.getToken(), "Token不应为null");
        assertEquals("Bearer", response.getTokenType(), "Token类型应为Bearer");
        assertEquals(testUser.getId(), response.getUserId(), "用户ID应匹配");
        assertEquals(testUser.getUsername(), response.getUsername(), "用户名应匹配");
        assertEquals(testUser.getRealName(), response.getRealName(), "真实姓名应匹配");
        assertNotNull(response.getRefreshToken(), "刷新Token不应为null");
        assertEquals(Duration.ofMinutes(15).toMillis(), response.getExpiresIn());
        assertEquals(Duration.ofDays(7).toMillis(), response.getRefreshExpiresIn());

        // 验证清除失败记录 - 使用LoginRateLimiter
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.1"));
        verify(refreshTokenService, times(1)).create(eq(testUser.getId()), eq(testUser.getUsername()));
        // 验证更新登录信息
        verify(userService, times(1)).updateUser(any(User.class));
    }

    // ==================== 登录失败场景 ====================

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void login_UserNotFound() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode(), exception.getCode(),
                "错误码应为用户名或密码错误");
        assertTrue(exception.getMessage().contains("用户名或密码错误"),
                "错误信息应包含提示");

        // 验证失败记录 - 使用LoginRateLimiter
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void login_InvalidPassword() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        testLoginRequest.setPassword("wrongpassword");

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("用户名或密码错误"));

        // 验证失败记录 - 使用LoginRateLimiter
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("登录失败 - 账号已禁用")
    void login_AccountDisabled() {
        // Arrange
        testUser.setStatus(0); // 禁用状态
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.ACCOUNT_DISABLED.getCode(), exception.getCode());

        // 不应该递增失败次数(因为用户存在且密码正确)
        verify(valueOperations, never()).increment(anyString());
    }

    // ==================== 账户锁定场景 ====================

    @Test
    @DisplayName("账户锁定 - 检查锁定状态")
    void login_AccountLocked() {
        // Arrange
        when(loginRateLimiter.isBlocked(eq("testuser"), anyString())).thenReturn(true);
        when(loginRateLimiter.getLockRemainingTime(eq("testuser"))).thenReturn(10L); // 10分钟

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.ACCOUNT_LOCKED.getCode(), exception.getCode());
        assertNotNull(exception.getMessage(), "错误消息不应为null");

        // 验证未调用后续逻辑
        verify(userService, never()).getUserByUsername(anyString());
    }

    @Test
    @DisplayName("账户锁定 - 失败5次触发锁定")
    void login_LockAfter5Failures() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(0); // 无剩余尝试，需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("1234"); // 提供正确验证码
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("用户名或密码错误"));

        // 验证失败记录
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("账户锁定 - 失败次数计数器")
    void login_FailCountIncrement() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 剩余2次，需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("1234");
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertTrue(exception.getMessage().contains("剩余1次尝试"),
                "应显示剩余尝试次数");

        // 验证失败记录
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("账户锁定 - 第一次失败设置TTL")
    void login_FirstFailSetTTL() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(4); // 剩余4次
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThrows(BusinessException.class, () -> authService.login(testLoginRequest));

        // 验证失败记录 - LoginRateLimiter会处理TTL
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    // ==================== 验证码校验场景 ====================

    @Test
    @DisplayName("验证码校验 - 失败3次后要求验证码")
    void login_RequireCaptchaAfter3Failures() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 剩余2次，需要验证码
        testLoginRequest.setCaptchaUuid(null); // 未提供验证码

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("验证码"));

        // 验证未调用后续逻辑
        verify(userService, never()).getUserByUsername(anyString());
    }

    @Test
    @DisplayName("验证码校验 - 验证码为空")
    void login_CaptchaEmpty() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode(null);

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("验证码"));
    }

    @Test
    @DisplayName("验证码校验 - 验证码已过期")
    void login_CaptchaExpired() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn(null); // 验证码不存在

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("验证码"));
    }

    @Test
    @DisplayName("验证码校验 - 验证码错误")
    void login_CaptchaIncorrect() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("5678"); // 正确验证码

        // Act & Assert
        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(testLoginRequest));

        assertEquals(ErrorCode.PARAM_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getMessage().contains("验证码"));
    }

    @Test
    @DisplayName("验证码校验 - 验证码正确后登录成功")
    void login_CaptchaCorrectAndLoginSuccess() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("1234"); // 验证码正确
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // Act
        LoginResponse response = authService.login(testLoginRequest);

        // Assert
        assertNotNull(response, "验证码正确应登录成功");
        assertNotNull(response.getToken());
        // 验证清除失败记录
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("验证码校验 - 大小写不敏感")
    void login_CaptchaCaseInsensitive() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 需要验证码
        testLoginRequest.setCaptchaUuid("uuid-123");
        testLoginRequest.setCaptchaCode("AbCd"); // 混合大小写
        when(valueOperations.get("captcha:uuid-123")).thenReturn("abcd"); // 小写
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // Act
        LoginResponse response = authService.login(testLoginRequest);

        // Assert
        assertNotNull(response, "验证码大小写不敏感应登录成功");
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.1"));
    }

    // ==================== 刷新 Token ====================

    @Test
    @DisplayName("刷新Token成功")
    void refreshToken_Success() {
        when(refreshTokenService.parse("old-refresh")).thenReturn(Optional.of(
                new RefreshTokenService.RefreshTokenPayload(testUser.getId(), testUser.getUsername())));
        when(userService.getUserById(testUser.getId())).thenReturn(testUser);
        when(refreshTokenService.rotate(eq(testUser.getId()), eq(testUser.getUsername()), eq("old-refresh")))
                .thenReturn(new RefreshTokenService.RefreshToken("new-refresh", Instant.now().plus(Duration.ofDays(7))));

        LoginResponse response = authService.refresh("old-refresh", "127.0.0.1");

        assertNotNull(response);
        assertEquals("new-refresh", response.getRefreshToken());
        verify(refreshTokenService, times(1)).rotate(eq(testUser.getId()), eq(testUser.getUsername()), eq("old-refresh"));
        verify(userService, times(1)).updateUser(any(User.class));
    }

    @Test
    @DisplayName("刷新Token失败 - Refresh Token无效")
    void refreshToken_Invalid() {
        when(refreshTokenService.parse("invalid")).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.refresh("invalid", "127.0.0.1"));

        assertEquals(ErrorCode.TOKEN_INVALID.getCode(), exception.getCode());
    }

    // ==================== 登出场景 ====================

    @Test
    @DisplayName("登出成功 - Token加入黑名单")
    void logout_Success() {
        // Arrange
        String token = "test-jwt-token";

        // Act
        Boolean result = authService.logout(token, "refresh-123");

        // Assert
        assertTrue(result, "登出应该成功");
        verify(tokenBlacklistService, times(1)).add(token);
        verify(refreshTokenService, times(1)).revoke("refresh-123");
    }

    @Test
    @DisplayName("登出成功 - Token为空")
    void logout_EmptyToken() {
        // Act
        Boolean result = authService.logout("", "");

        // Assert
        assertTrue(result, "空Token登出应该成功");
        verify(tokenBlacklistService, never()).add(anyString());
        verify(refreshTokenService, never()).revoke(anyString());
    }

    @Test
    @DisplayName("登出成功 - Token为null")
    void logout_NullToken() {
        // Act
        Boolean result = authService.logout(null, null);

        // Assert
        assertTrue(result, "null Token登出应该成功");
        verify(tokenBlacklistService, never()).add(anyString());
        verify(refreshTokenService, never()).revoke(anyString());
    }

    // ==================== 边界场景 ====================

    @Test
    @DisplayName("边界场景 - 失败计数器返回null")
    void login_FailCountNull() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(5);
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThrows(BusinessException.class, () -> authService.login(testLoginRequest));

        // 验证失败记录
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.1"));
    }

    @Test
    @DisplayName("边界场景 - 登录信息更新")
    void login_UpdateLoginInfo() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        LocalDateTime beforeLogin = LocalDateTime.now();

        // Act
        authService.login(testLoginRequest);

        // Assert
        verify(userService, times(1)).updateUser(argThat(user -> {
            assertNotNull(user.getLastLoginTime(), "最后登录时间应更新");
            assertTrue(user.getLastLoginTime().isAfter(beforeLogin) ||
                            user.getLastLoginTime().isEqual(beforeLogin),
                    "最后登录时间应为当前时间");
            assertEquals("192.168.1.1", user.getLastLoginIp(), "登录IP应更新");
            assertEquals(0, user.getLoginFailCount(), "失败次数应重置为0");
            assertNull(user.getLockTime(), "锁定时间应清空");
            return true;
        }));
    }

    @Test
    @DisplayName("边界场景 - 清除失败记录")
    void login_ClearFailRecordOnSuccess() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // Act
        authService.login(testLoginRequest);

        // Assert
        // 验证清除失败记录 - 使用LoginRateLimiter
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.1"));
    }
}
