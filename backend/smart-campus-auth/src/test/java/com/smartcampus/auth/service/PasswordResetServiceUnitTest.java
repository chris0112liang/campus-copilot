package com.smartcampus.auth.service;

import com.smartcampus.auth.service.impl.PasswordResetServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 密码重置服务单元测试
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 纯单元测试，不依赖Spring Context
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("密码重置服务单元测试")
@ExtendWith(MockitoExtension.class)
class PasswordResetServiceUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordPolicyService passwordPolicyService;

    @Mock
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private com.smartcampus.common.infrastructure.sms.SmsService smsService;

    @InjectMocks
    private PasswordResetServiceImpl passwordResetService;

    private User testUser;

    @BeforeEach
    public void setUp() {
        // @InjectMocks 已自动注入依赖，但需要手动设置 smsService（因为它不是 final 字段）
        // 使用反射设置 smsService
        try {
            java.lang.reflect.Field smsServiceField = PasswordResetServiceImpl.class.getDeclaredField("smsService");
            smsServiceField.setAccessible(true);
            smsServiceField.set(passwordResetService, smsService);
        } catch (Exception e) {
            throw new RuntimeException("设置 smsService 失败", e);
        }

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");

        // 设置RedisTemplate的默认行为（使用lenient避免UnnecessaryStubbingException）
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // Mock PasswordEncoder.encode() 返回加密后的密码（模拟真实场景）
        lenient().when(passwordEncoder.encode(anyString())).thenAnswer(invocation -> 
            "$2a$10$" + invocation.getArgument(0)); // 简化的 BCrypt 格式
    }

    @Test
    @DisplayName("1. 发送重置验证码到邮箱 - 成功")
    void testSendResetCodeByEmail_Success() {
        // Given
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // When
        boolean result = passwordResetService.sendResetCode("testuser", "email");

        // Then
        assertTrue(result);
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
        verify(valueOperations, times(1)).set(
                eq("password_reset:testuser"),
                anyString(),
                eq(15L),
                eq(TimeUnit.MINUTES)
        );
    }

    @Test
    @DisplayName("2. 发送重置验证码 - 用户不存在")
    void testSendResetCode_UserNotFound() {
        // Given
        when(userService.getUserByUsername("nonexistent")).thenReturn(null);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            passwordResetService.sendResetCode("nonexistent", "email");
        });
    }

    @Test
    @DisplayName("3. 验证重置验证码 - 成功")
    void testVerifyResetCode_Success() {
        // Given
        String code = "123456";
        when(valueOperations.get("password_reset:testuser")).thenReturn(code);

        // When
        boolean result = passwordResetService.verifyResetCode("testuser", code);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("4. 验证重置验证码 - 验证码错误")
    void testVerifyResetCode_InvalidCode() {
        // Given
        when(valueOperations.get("password_reset:testuser")).thenReturn("123456");

        // When
        boolean result = passwordResetService.verifyResetCode("testuser", "999999");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("5. 验证重置验证码 - 验证码过期")
    void testVerifyResetCode_Expired() {
        // Given
        when(valueOperations.get("password_reset:testuser")).thenReturn(null);

        // When
        boolean result = passwordResetService.verifyResetCode("testuser", "123456");

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("6. 重置密码 - 成功")
    void testResetPassword_Success() {
        // Given
        String code = "123456";
        String newPassword = "NewPassword123!";
        when(valueOperations.get("password_reset:testuser")).thenReturn(code);
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        when(passwordPolicyService.validatePassword(newPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.success());
        when(passwordPolicyService.isPasswordInHistory(eq(1L), anyString())).thenReturn(false);

        // When
        boolean result = passwordResetService.resetPassword("testuser", code, newPassword);

        // Then
        assertTrue(result);
        verify(redisTemplate, times(1)).delete("password_reset:testuser");
        verify(userService, times(1)).updateUser(any(User.class));
        verify(passwordPolicyService, times(1)).savePasswordHistory(eq(1L), anyString());
        verify(passwordPolicyService, times(1)).updatePasswordChangeTime(1L);
        verify(passwordPolicyService, times(1)).clearInitialPasswordFlag(1L);
    }

    @Test
    @DisplayName("7. 重置密码 - 验证码错误")
    void testResetPassword_InvalidCode() {
        // Given
        when(valueOperations.get("password_reset:testuser")).thenReturn("123456");

        // When & Then
        assertThrows(BusinessException.class, () -> {
            passwordResetService.resetPassword("testuser", "999999", "NewPassword123!");
        });
    }

    @Test
    @DisplayName("8. 重置密码 - 新密码不符合策略")
    void testResetPassword_WeakPassword() {
        // Given
        String code = "123456";
        String weakPassword = "123";
        when(valueOperations.get("password_reset:testuser")).thenReturn(code);
        when(passwordPolicyService.validatePassword(weakPassword))
                .thenReturn(PasswordPolicyService.ValidationResult.failure(
                        java.util.Arrays.asList("密码长度不足")
                ));

        // When & Then
        assertThrows(BusinessException.class, () -> {
            passwordResetService.resetPassword("testuser", code, weakPassword);
        });
    }

    @Test
    @DisplayName("9. 发送重置链接到邮箱 - 成功")
    void testSendResetLinkByEmail_Success() {
        // Given
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);

        // When
        String resetLink = passwordResetService.generateResetLink("testuser");

        // Then
        assertNotNull(resetLink);
        assertTrue(resetLink.contains("token="));
        verify(valueOperations, times(1)).set(
                anyString(),
                eq("testuser"),
                eq(30L),
                eq(TimeUnit.MINUTES)
        );
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    @DisplayName("10. 验证重置链接Token - 成功")
    void testVerifyResetToken_Success() {
        // Given
        String token = "valid-token-123";
        when(valueOperations.get("password_reset_token:" + token)).thenReturn("testuser");

        // When
        String username = passwordResetService.verifyResetToken(token);

        // Then
        assertEquals("testuser", username);
    }

    @Test
    @DisplayName("11. 验证重置链接Token - Token无效")
    void testVerifyResetToken_Invalid() {
        // Given
        String token = "invalid-token";
        when(valueOperations.get("password_reset_token:" + token)).thenReturn(null);

        // When
        String username = passwordResetService.verifyResetToken(token);

        // Then
        assertNull(username);
    }

    @Test
    @DisplayName("12. 限制发送频率 - 60秒内只能发送一次")
    void testSendResetCode_RateLimit() {
        // Given
        lenient().when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        when(redisTemplate.hasKey("password_reset_sent:testuser")).thenReturn(true);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            passwordResetService.sendResetCode("testuser", "email");
        });
    }
}
