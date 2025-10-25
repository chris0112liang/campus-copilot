package com.smartcampus.auth.service;

import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.interceptor.LoginRateLimiter;
import com.smartcampus.auth.service.impl.AuthServiceImpl;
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
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AuthService 单元测试
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 艹！认证服务的测试，BaSui我要把各种登录场景都测个底朝天
 */
@MockitoSettings(strictness = Strictness.LENIENT)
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
    private SessionConcurrencyService sessionConcurrencyService;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginRequest loginRequest;
    private User mockUser;

    @BeforeEach
    public void setUp() {
        // 准备登录请求数据
        loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        loginRequest.setIp("192.168.1.100");

        // 准备Mock用户数据
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("testuser");
        // 密码是"password123"的BCrypt加密结果
        // 使用与 PasswordUtil 相同的加密方式生成密码
        mockUser.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("password123"));
        mockUser.setRealName("测试用户");
        mockUser.setStatus(1); // 正常状态
        mockUser.setLoginFailCount(0);

        // 默认Redis操作Mock
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(redisTemplate.hasKey(anyString())).thenReturn(false);

        // 默认LoginRateLimiter Mock
        when(loginRateLimiter.isIpBlacklisted(anyString())).thenReturn(false);
        when(loginRateLimiter.isBlocked(anyString(), anyString())).thenReturn(false);
        when(loginRateLimiter.getRemainingAttempts(anyString())).thenReturn(5);
        doNothing().when(loginRateLimiter).recordFailedAttempt(anyString(), anyString());
        doNothing().when(loginRateLimiter).clearFailedAttempts(anyString(), anyString());

        // 默认 RefreshTokenService Mock
        when(refreshTokenService.create(anyLong(), anyString())).thenAnswer(invocation ->
                new RefreshTokenService.RefreshToken("refresh-token-value",
                        Instant.now().plus(Duration.ofDays(7))));

        // 默认 SessionConcurrencyService Mock（不踢出任何设备）
        when(sessionConcurrencyService.registerSession(anyLong(), anyString())).thenReturn(null);
        doNothing().when(sessionConcurrencyService).revokeSession(anyLong(), anyString());
    }

    // ==================== 登录成功场景 ====================

    @Test
    @DisplayName("登录成功 - 正常场景（首次登录）")
    void login_Success_FirstAttempt() {
        // Arrange
        when(valueOperations.get(startsWith("login:fail:"))).thenReturn(null); // 无失败记录
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotEmpty();
        assertThat(response.getRefreshToken()).isNotEmpty();
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getRealName()).isEqualTo("测试用户");
        assertThat(response.getExpiresIn()).isEqualTo(Duration.ofMinutes(15).toMillis());
        assertThat(response.getRefreshToken()).isNotBlank();
        assertThat(response.getRefreshExpiresIn()).isEqualTo(Duration.ofDays(7).toMillis());

        // 验证LoginRateLimiter清除失败记录
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.100"));

        // 验证用户登录信息更新
        verify(userService, times(1)).updateUser(argThat(user ->
                user.getId().equals(1L)
                        && user.getLastLoginIp().equals("192.168.1.100")
                        && user.getLoginFailCount() == 0
                        && user.getLastLoginTime() != null
        ));
    }

    @Test
    @DisplayName("登录成功 - 有历史失败记录但未达到锁定阈值")
    void login_Success_WithPreviousFailures() {
        // Arrange
        when(valueOperations.get("login:fail:testuser")).thenReturn("2"); // 2次失败记录
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotEmpty();

        // 验证失败记录被清除
        verify(loginRateLimiter, times(1)).clearFailedAttempts(eq("testuser"), eq("192.168.1.100"));
    }

    // ==================== 账户锁定场景 ====================

    @Test
    @DisplayName("登录失败 - 账户已被锁定")
    void login_Fail_AccountLocked() {
        // Arrange
        when(loginRateLimiter.isBlocked(eq("testuser"), anyString())).thenReturn(true);
        when(loginRateLimiter.getLockRemainingTime(eq("testuser"))).thenReturn(10L); // 10分钟

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.ACCOUNT_LOCKED.getCode());

        // 验证不会查询用户
        verify(userService, never()).getUserByUsername(anyString());
    }

    // ==================== 验证码校验场景 ====================

    @Test
    @DisplayName("登录失败 - 失败3次后未提供验证码")
    void login_Fail_CaptchaRequired_NotProvided() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2); // 剩余2次
        loginRequest.setCaptchaUuid(null);
        loginRequest.setCaptchaCode(null);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("请输入验证码")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.PARAM_ERROR.getCode());
    }

    @Test
    @DisplayName("登录失败 - 验证码错误")
    void login_Fail_CaptchaIncorrect() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2);
        loginRequest.setCaptchaUuid("uuid-123");
        loginRequest.setCaptchaCode("ABCD");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("EFGH"); // 正确验证码不匹配

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("验证码错误")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.PARAM_ERROR.getCode());
    }

    @Test
    @DisplayName("登录失败 - 验证码已过期")
    void login_Fail_CaptchaExpired() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2);
        loginRequest.setCaptchaUuid("uuid-123");
        loginRequest.setCaptchaCode("ABCD");
        when(valueOperations.get("captcha:uuid-123")).thenReturn(null); // 验证码已过期

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("验证码已过期")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.PARAM_ERROR.getCode());
    }

    @Test
    @DisplayName("登录成功 - 验证码正确（忽略大小写）")
    void login_Success_CaptchaCorrect_CaseInsensitive() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(2);
        loginRequest.setCaptchaUuid("uuid-123");
        loginRequest.setCaptchaCode("abcd"); // 小写
        when(valueOperations.get("captcha:uuid-123")).thenReturn("ABCD"); // 大写
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotEmpty();
        assertThat(response.getRefreshToken()).isNotEmpty();

        // 验证验证码被删除
        verify(redisTemplate, times(1)).delete("captcha:uuid-123");
    }

    // ==================== 用户验证场景 ====================

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void login_Fail_UserNotFound() {
        // Arrange
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名或密码错误")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode());

        // 验证失败记录被记录
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void login_Fail_WrongPassword() {
        // Arrange
        loginRequest.setPassword("wrongpassword");
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("用户名或密码错误")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode());

        // 验证失败记录被记录
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("登录失败 - 账号已被禁用")
    void login_Fail_AccountDisabled() {
        // Arrange
        mockUser.setStatus(0); // 禁用状态
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("账号已被禁用")
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.ACCOUNT_DISABLED.getCode());

        // 验证不会更新用户信息
        verify(userService, never()).updateUser(any(User.class));
    }

    // ==================== 失败计数和锁定逻辑 ====================

    @Test
    @DisplayName("登录失败 - 第1次失败（提示剩余4次）")
    void login_Fail_FirstFailure() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(5); // 剩余5次
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("剩余4次尝试");

        // 验证记录失败
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("登录失败 - 第3次失败（提示剩余2次）")
    void login_Fail_ThirdFailure() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(3); // 剩余3次
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("剩余2次尝试");

        // 验证记录失败
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("登录失败 - 第5次失败触发账户锁定")
    void login_Fail_FifthFailure_AccountLocked() {
        // Arrange
        when(loginRateLimiter.getRemainingAttempts("testuser")).thenReturn(1); // 剩余1次
        loginRequest.setCaptchaUuid("uuid-123");
        loginRequest.setCaptchaCode("1234");
        when(valueOperations.get("captcha:uuid-123")).thenReturn("1234");
        when(userService.getUserByUsername("testuser")).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("剩余0次尝试");

        // 验证记录失败
        verify(loginRateLimiter, times(1)).recordFailedAttempt(eq("testuser"), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("登录失败 - 第6次失败（已触发锁定）")
    void login_Fail_SixthFailure_AlreadyLocked() {
        // Arrange - 账户已经被锁定
        when(loginRateLimiter.isBlocked(eq("testuser"), anyString())).thenReturn(true);
        when(loginRateLimiter.getLockRemainingTime(eq("testuser"))).thenReturn(15L);

        // Act & Assert
        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getCode())
                .isEqualTo(ErrorCode.ACCOUNT_LOCKED.getCode());
    }

    // ==================== 登出场景 ====================

    @Test
    @DisplayName("登出成功 - 正常Token")
    void logout_Success_WithToken() {
        // Arrange
        String token = "valid-jwt-token-12345";
        doNothing().when(tokenBlacklistService).add(token);
        doNothing().when(refreshTokenService).revoke("refresh-token");

        // Act
        Boolean result = authService.logout(token, "refresh-token");

        // Assert
        assertThat(result).isTrue();
        verify(tokenBlacklistService, times(1)).add(token);
        verify(refreshTokenService, times(1)).revoke("refresh-token");

        // 验证SecurityContext被清除
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("登出成功 - Token为null")
    void logout_Success_WithNullToken() {
        // Act
        Boolean result = authService.logout(null, null);

        // Assert
        assertThat(result).isTrue();
        // 验证Token不会被加入黑名单
        verify(tokenBlacklistService, never()).add(anyString());
        verify(refreshTokenService, never()).revoke(anyString());
    }

    @Test
    @DisplayName("登出成功 - Token为空字符串")
    void logout_Success_WithEmptyToken() {
        // Act
        Boolean result = authService.logout("", " ");

        // Assert
        assertThat(result).isTrue();
        // 验证Token不会被加入黑名单
        verify(tokenBlacklistService, never()).add(anyString());
        verify(refreshTokenService, never()).revoke(anyString());
    }

    @Test
    @DisplayName("登出成功 - Token为空白字符串")
    void logout_Success_WithBlankToken() {
        // Act
        Boolean result = authService.logout("   ", "");

        // Assert
        assertThat(result).isTrue();
        // 验证Token不会被加入黑名单
        verify(tokenBlacklistService, never()).add(anyString());
        verify(refreshTokenService, never()).revoke(anyString());
    }

    // ==================== 用户信息更新验证 ====================

    @Test
    @DisplayName("登录成功 - 验证用户登录信息正确更新")
    void login_Success_VerifyUserInfoUpdate() {
        // Arrange
        when(valueOperations.get("login:fail:testuser")).thenReturn(null);
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        LocalDateTime beforeLogin = LocalDateTime.now();

        // Act
        authService.login(loginRequest);

        // Assert
        verify(userService, times(1)).updateUser(argThat(user -> {
            // 验证各个字段是否正确更新
            boolean idMatches = user.getId().equals(1L);
            boolean ipMatches = user.getLastLoginIp().equals("192.168.1.100");
            boolean failCountReset = user.getLoginFailCount() == 0;
            boolean lockTimeCleared = user.getLockTime() == null;
            boolean loginTimeUpdated = user.getLastLoginTime() != null
                    && !user.getLastLoginTime().isBefore(beforeLogin);

            return idMatches && ipMatches && failCountReset && lockTimeCleared && loginTimeUpdated;
        }));
    }

    // ==================== Token生成验证 ====================

    @Test
    @DisplayName("登录成功 - 验证Token结构（JWT格式）")
    void login_Success_VerifyTokenFormat() {
        // Arrange
        when(valueOperations.get("login:fail:testuser")).thenReturn(null);
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert
        assertThat(response.getToken())
                .isNotEmpty()
                .startsWith("eyJ") // JWT标准前缀（Base64编码的{"alg":"HS256","typ":"JWT"}）
                .contains("."); // JWT格式包含两个点分隔符
    }

    @Test
    @DisplayName("登录成功 - 验证响应完整性")
    void login_Success_VerifyResponseCompleteness() {
        // Arrange
        when(valueOperations.get("login:fail:testuser")).thenReturn(null);
        when(userService.getUserByUsername("testuser")).thenReturn(mockUser);
        when(userService.updateUser(any(User.class))).thenReturn(true);

        // Act
        LoginResponse response = authService.login(loginRequest);

        // Assert - 验证所有必要字段都已填充
        assertThat(response.getToken()).isNotEmpty();
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(Duration.ofMinutes(15).toMillis());
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getRealName()).isEqualTo("测试用户");
        assertThat(response.getRefreshToken()).isNotBlank();
        assertThat(response.getRefreshExpiresIn()).isEqualTo(Duration.ofDays(7).toMillis());
    }
}
