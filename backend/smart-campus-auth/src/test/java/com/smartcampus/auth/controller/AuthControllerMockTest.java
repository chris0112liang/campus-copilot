package com.smartcampus.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.auth.dto.LoginRequest;
import com.smartcampus.auth.dto.RefreshTokenRequest;
import com.smartcampus.auth.service.AuthService;
import com.smartcampus.auth.vo.LoginResponse;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.core.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AuthController 纯Mock单元测试（无Spring Context）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description TDD重构 - 使用纯Mock测试，无需加载Spring Context，执行速度更快
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证控制器Mock测试")
@ExtendWith(MockitoExtension.class)
class AuthControllerMockTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper;
    private LoginResponse mockLoginResponse;

    @BeforeEach
    public void setUp() {
        // 手动创建MockMvc（无需Spring Context）
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler()) // 添加全局异常处理
                .build();

        // 初始化ObjectMapper
        objectMapper = new ObjectMapper();

        // 准备登录响应Mock数据
        mockLoginResponse = new LoginResponse();
        mockLoginResponse.setToken("mock-jwt-token-12345");
        mockLoginResponse.setTokenType("Bearer");
        mockLoginResponse.setRefreshToken("mock-refresh-token-67890");
        mockLoginResponse.setExpiresIn(Duration.ofMinutes(15).toMillis());
        mockLoginResponse.setRefreshExpiresIn(Duration.ofDays(7).toMillis());
        mockLoginResponse.setUserId(1L);
        mockLoginResponse.setUsername("testuser");
        mockLoginResponse.setRealName("测试用户");
    }

    // ==================== 登录接口测试 ====================

    @Test
    @DisplayName("登录成功 - 正常场景")
    void login_Success() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        
        when(authService.login(any(LoginRequest.class))).thenReturn(mockLoginResponse);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .header("X-Forwarded-For", "192.168.1.100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("mock-jwt-token-12345"))
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        // 验证Service被调用
        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("登录失败 - 用户名或密码错误")
    void login_InvalidCredentials() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("wronguser");
        loginRequest.setPassword("wrongpass");
        
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BusinessException(ErrorCode.USERNAME_OR_PASSWORD_ERROR));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest()) // 400
                .andExpect(jsonPath("$.code").value(ErrorCode.USERNAME_OR_PASSWORD_ERROR.getCode()));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("登录失败 - 账户已锁定")
    void login_AccountLocked() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("lockeduser");
        loginRequest.setPassword("password123");
        
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BusinessException(ErrorCode.ACCOUNT_LOCKED, "账户已被锁定，请15分钟后重试"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.ACCOUNT_LOCKED.getCode()));

        verify(authService, times(1)).login(any(LoginRequest.class));
    }

    @Test
    @DisplayName("登录成功 - IP地址获取（X-Forwarded-For）")
    void login_GetIpFromXForwardedFor() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        
        when(authService.login(any(LoginRequest.class))).thenReturn(mockLoginResponse);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .header("X-Forwarded-For", "10.0.0.1, 192.168.1.1"))
                .andExpect(status().isOk());

        // 验证IP被正确解析（取第一个）
        verify(authService, times(1)).login(argThat(request ->
                "10.0.0.1".equals(request.getIp())
        ));
    }

    @Test
    @DisplayName("登录成功 - IP地址获取（X-Real-IP）")
    void login_GetIpFromXRealIp() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        when(authService.login(any(LoginRequest.class))).thenReturn(mockLoginResponse);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .header("X-Real-IP", "172.16.0.1"))
                .andExpect(status().isOk());

        // 验证IP被正确解析
        verify(authService, times(1)).login(argThat(request ->
                "172.16.0.1".equals(request.getIp())
        ));
    }

    // ==================== 登出接口测试 ====================

    @Test
    @DisplayName("登出成功 - 正常场景")
    void logout_Success() throws Exception {
        // Arrange
        when(authService.logout(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer test-jwt-token-12345")
                .header("X-Refresh-Token", "refresh-token-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        // 验证Service被调用
        verify(authService, times(1)).logout("test-jwt-token-12345", "refresh-token-123");
    }

    @Test
    @DisplayName("登出成功 - Token为空")
    void logout_EmptyToken() throws Exception {
        // Arrange
        when(authService.logout(any(), any())).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(true));

        // 验证Service被调用（null参数）
        verify(authService, times(1)).logout(isNull(), isNull());
    }

    @Test
    @DisplayName("登出成功 - Token格式错误（无Bearer前缀）")
    void logout_InvalidTokenFormat() throws Exception {
        // Arrange
        when(authService.logout(any(), any())).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "InvalidFormatToken"))
                .andExpect(status().isOk());

        // 验证传递null
        verify(authService, times(1)).logout(isNull(), isNull());
    }

    @Test
    @DisplayName("登出成功 - Bearer前缀正常解析")
    void logout_BearerPrefixParsed() throws Exception {
        // Arrange
        when(authService.logout(anyString(), any())).thenReturn(true);

        // Act & Assert
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer actual-token-value"))
                .andExpect(status().isOk());

        // 验证Token被正确提取
        verify(authService, times(1)).logout(eq("actual-token-value"), isNull());
    }

    // ==================== 刷新接口测试 ====================

    @Test
    @DisplayName("刷新Token成功")
    void refreshToken_Success() throws Exception {
        // Arrange
        RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
        refreshRequest.setRefreshToken("refresh-token");
        
        when(authService.refresh(eq("refresh-token"), anyString())).thenReturn(mockLoginResponse);

        // Act & Assert
        mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest))
                .header("X-Real-IP", "127.0.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value("mock-jwt-token-12345"))
                .andExpect(jsonPath("$.data.refreshToken").value("mock-refresh-token-67890"));

        verify(authService, times(1)).refresh(eq("refresh-token"), anyString());
    }

    @Test
    @DisplayName("刷新Token失败 - 无效Token")
    void refreshToken_Invalid() throws Exception {
        // Arrange
        RefreshTokenRequest refreshRequest = new RefreshTokenRequest();
        refreshRequest.setRefreshToken("invalid-token");
        
        when(authService.refresh(eq("invalid-token"), anyString()))
                .thenThrow(new BusinessException(ErrorCode.TOKEN_INVALID));

        // Act & Assert
        mockMvc.perform(post("/api/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.TOKEN_INVALID.getCode()));

        verify(authService, times(1)).refresh(eq("invalid-token"), anyString());
    }
}
