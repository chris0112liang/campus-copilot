package com.smartcampus.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 密码策略服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("密码策略服务测试")
@ExtendWith(MockitoExtension.class)
class PasswordPolicyServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private PasswordPolicyService passwordPolicyService;

    private Map<String, String> storage;

    @BeforeEach
    public void setUp() {
        storage = new ConcurrentHashMap<>();
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // Mock Redis operations
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            storage.put(key, value);
            return null;
        }).when(valueOperations).set(anyString(), anyString(), any());

        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return storage.get(key);
        }).when(valueOperations).get(anyString());

        lenient().when(redisTemplate.keys(anyString())).thenReturn(storage.keySet());

        passwordPolicyService = new com.smartcampus.auth.service.impl.PasswordPolicyServiceImpl(redisTemplate);
        
        // 使用反射设置配置参数
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "minLength", 8);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "maxLength", 32);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "requireUppercase", true);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "requireLowercase", true);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "requireDigit", true);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "requireSpecial", true);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "expiryDays", 90);
        org.springframework.test.util.ReflectionTestUtils.setField(passwordPolicyService, "historyCount", 5);
    }

    // ==================== 密码强度验证测试 ====================

    @Test
    @DisplayName("测试强密码 - 符合所有规则")
    void testValidatePassword_StrongPassword() {
        // Given: 符合所有规则的强密码 (避免使用admin等常用词)
        String password = "MyStr0ng@Pass";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    @DisplayName("测试弱密码 - 长度不足")
    void testValidatePassword_TooShort() {
        // Given: 长度不足的密码
        String password = "Ab@12";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码长度必须至少8个字符");
    }

    @Test
    @DisplayName("测试弱密码 - 缺少大写字母")
    void testValidatePassword_NoUppercase() {
        // Given: 缺少大写字母
        String password = "admin@123456";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码必须包含至少一个大写字母");
    }

    @Test
    @DisplayName("测试弱密码 - 缺少小写字母")
    void testValidatePassword_NoLowercase() {
        // Given: 缺少小写字母
        String password = "ADMIN@123456";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码必须包含至少一个小写字母");
    }

    @Test
    @DisplayName("测试弱密码 - 缺少数字")
    void testValidatePassword_NoDigit() {
        // Given: 缺少数字
        String password = "Admin@abcdef";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码必须包含至少一个数字");
    }

    @Test
    @DisplayName("测试弱密码 - 缺少特殊字符")
    void testValidatePassword_NoSpecialChar() {
        // Given: 缺少特殊字符
        String password = "Admin123456";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码必须包含至少一个特殊字符");
    }

    @Test
    @DisplayName("测试弱密码 - 包含连续字符")
    void testValidatePassword_ConsecutiveChars() {
        // Given: 包含连续字符
        String password = "Admin@123abc";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码不能包含3个或以上连续的字符");
    }

    @Test
    @DisplayName("测试弱密码 - 包含常用弱密码")
    void testValidatePassword_CommonWeakPassword() {
        // Given: 常用弱密码
        String password = "Password@123";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("密码过于简单，请使用更复杂的密码");
    }

    @Test
    @DisplayName("测试密码 - 多个错误")
    void testValidatePassword_MultipleErrors() {
        // Given: 有多个问题的密码
        String password = "abc";

        // When
        PasswordPolicyService.ValidationResult result = passwordPolicyService.validatePassword(password);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).hasSizeGreaterThan(1);
    }

    // ==================== 密码历史记录测试 ====================

    @Test
    @DisplayName("保存密码历史记录")
    void testSavePasswordHistory() {
        // Given
        Long userId = 1001L;
        String passwordHash = "hashed_password_1";

        // When
        passwordPolicyService.savePasswordHistory(userId, passwordHash);

        // Then: 验证保存到Redis
        verify(valueOperations).set(contains("pwd:history:" + userId), eq(passwordHash), any());
    }

    @Test
    @DisplayName("检查密码是否在历史记录中 - 存在")
    void testCheckPasswordHistory_Exists() {
        // Given: 密码已在历史记录中
        Long userId = 1001L;
        String passwordHash = "hashed_password_1";
        
        // 模拟Redis中已有历史记录
        String historyKey = "pwd:history:" + userId + ":1000000";
        storage.put(historyKey, passwordHash);
        when(redisTemplate.keys("pwd:history:" + userId + ":*"))
            .thenReturn(java.util.Collections.singleton(historyKey));
        when(valueOperations.get(historyKey)).thenReturn(passwordHash);

        // When
        boolean exists = passwordPolicyService.isPasswordInHistory(userId, passwordHash);

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查密码是否在历史记录中 - 不存在")
    void testCheckPasswordHistory_NotExists() {
        // Given: 密码不在历史记录中，历史记录为空
        Long userId = 1001L;
        String newPasswordHash = "new_hashed_password";
        
        // 模拟空的历史记录
        when(redisTemplate.keys("pwd:history:" + userId + ":*")).thenReturn(java.util.Collections.emptySet());

        // When
        boolean exists = passwordPolicyService.isPasswordInHistory(userId, newPasswordHash);

        // Then
        assertThat(exists).isFalse();
    }

    // ==================== 密码有效期测试 ====================

    @Test
    @DisplayName("检查密码是否过期 - 已过期")
    void testCheckPasswordExpired_Expired() {
        // Given: 密码已过期（90天前修改）
        Long userId = 1001L;
        long expiredTime = System.currentTimeMillis() - (91 * 24 * 60 * 60 * 1000L);
        
        when(valueOperations.get("pwd:last_change:" + userId))
            .thenReturn(String.valueOf(expiredTime));

        // When
        boolean expired = passwordPolicyService.isPasswordExpired(userId);

        // Then
        assertThat(expired).isTrue();
    }

    @Test
    @DisplayName("检查密码是否过期 - 未过期")
    void testCheckPasswordExpired_NotExpired() {
        // Given: 密码未过期（30天前修改）
        Long userId = 1001L;
        long recentTime = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);
        
        when(valueOperations.get("pwd:last_change:" + userId))
            .thenReturn(String.valueOf(recentTime));

        // When
        boolean expired = passwordPolicyService.isPasswordExpired(userId);

        // Then
        assertThat(expired).isFalse();
    }

    @Test
    @DisplayName("检查密码是否过期 - 从未修改过")
    void testCheckPasswordExpired_NeverChanged() {
        // Given: 从未修改过密码
        Long userId = 1001L;
        when(valueOperations.get("pwd:last_change:" + userId)).thenReturn(null);

        // When
        boolean expired = passwordPolicyService.isPasswordExpired(userId);

        // Then: 应该返回已过期（强制首次登录修改）
        assertThat(expired).isTrue();
    }

    @Test
    @DisplayName("获取密码剩余有效天数")
    void testGetPasswordRemainingDays() {
        // Given: 密码60天前修改
        Long userId = 1001L;
        long changeTime = System.currentTimeMillis() - (60L * 24 * 60 * 60 * 1000);
        
        when(valueOperations.get("pwd:last_change:" + userId))
            .thenReturn(String.valueOf(changeTime));

        // When
        int remainingDays = passwordPolicyService.getPasswordRemainingDays(userId);

        // Then: 剩余30天（90天有效期 - 60天已使用）
        assertThat(remainingDays).isEqualTo(30);
    }

    @Test
    @DisplayName("更新密码修改时间")
    void testUpdatePasswordChangeTime() {
        // Given
        Long userId = 1001L;

        // When
        passwordPolicyService.updatePasswordChangeTime(userId);

        // Then
        verify(valueOperations).set(eq("pwd:last_change:" + userId), anyString(), any());
    }

    // ==================== 初始密码标记测试 ====================

    @Test
    @DisplayName("标记为初始密码")
    void testMarkAsInitialPassword() {
        // Given
        Long userId = 1001L;

        // When
        passwordPolicyService.markAsInitialPassword(userId);

        // Then
        verify(valueOperations).set(eq("pwd:initial:" + userId), eq("true"), any());
    }

    @Test
    @DisplayName("检查是否为初始密码 - 是")
    void testIsInitialPassword_Yes() {
        // Given
        Long userId = 1001L;
        when(valueOperations.get("pwd:initial:" + userId)).thenReturn("true");

        // When
        boolean isInitial = passwordPolicyService.isInitialPassword(userId);

        // Then
        assertThat(isInitial).isTrue();
    }

    @Test
    @DisplayName("检查是否为初始密码 - 否")
    void testIsInitialPassword_No() {
        // Given
        Long userId = 1001L;
        when(valueOperations.get("pwd:initial:" + userId)).thenReturn(null);

        // When
        boolean isInitial = passwordPolicyService.isInitialPassword(userId);

        // Then
        assertThat(isInitial).isFalse();
    }

    @Test
    @DisplayName("清除初始密码标记")
    void testClearInitialPasswordFlag() {
        // Given
        Long userId = 1001L;

        // When
        passwordPolicyService.clearInitialPasswordFlag(userId);

        // Then
        verify(redisTemplate).delete("pwd:initial:" + userId);
    }

    // ==================== 密码强度评分测试 ====================

    @Test
    @DisplayName("评估密码强度 - 弱密码")
    void testEvaluatePasswordStrength_Weak() {
        // Given: 简单密码
        String password = "password";

        // When
        PasswordPolicyService.PasswordStrength strength = passwordPolicyService.evaluatePasswordStrength(password);

        // Then
        assertThat(strength).isEqualTo(PasswordPolicyService.PasswordStrength.WEAK);
    }

    @Test
    @DisplayName("评估密码强度 - 中等密码")
    void testEvaluatePasswordStrength_Medium() {
        // Given: 中等复杂度密码
        String password = "Admin123";

        // When
        PasswordPolicyService.PasswordStrength strength = passwordPolicyService.evaluatePasswordStrength(password);

        // Then
        assertThat(strength).isEqualTo(PasswordPolicyService.PasswordStrength.MEDIUM);
    }

    @Test
    @DisplayName("评估密码强度 - 强密码")
    void testEvaluatePasswordStrength_Strong() {
        // Given: 复杂密码
        String password = "Admin@123456";

        // When
        PasswordPolicyService.PasswordStrength strength = passwordPolicyService.evaluatePasswordStrength(password);

        // Then
        assertThat(strength).isEqualTo(PasswordPolicyService.PasswordStrength.STRONG);
    }

    @Test
    @DisplayName("评估密码强度 - 非常强的密码")
    void testEvaluatePasswordStrength_VeryStrong() {
        // Given: 非常复杂的密码
        String password = "MyV3ry$tr0ng&C0mpl3xP@ssw0rd!2024";

        // When
        PasswordPolicyService.PasswordStrength strength = passwordPolicyService.evaluatePasswordStrength(password);

        // Then
        assertThat(strength).isEqualTo(PasswordPolicyService.PasswordStrength.VERY_STRONG);
    }
}
