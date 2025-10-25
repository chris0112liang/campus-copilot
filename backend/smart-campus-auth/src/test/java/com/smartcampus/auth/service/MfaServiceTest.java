package com.smartcampus.auth.service;

import com.smartcampus.auth.service.impl.MfaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MFA多因素认证服务测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MFA多因素认证服务测试")
@ExtendWith(MockitoExtension.class)
class MfaServiceTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private MfaService mfaService;
    private Map<String, String> storage;

    private static final Long TEST_USER_ID = 1001L;
    private static final String TEST_USERNAME = "testuser";

    @BeforeEach
    public void setUp() {
        storage = new ConcurrentHashMap<>();
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // Mock Redis set operations
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            String value = invocation.getArgument(1);
            storage.put(key, value);
            return null;
        }).when(valueOperations).set(anyString(), anyString(), any());

        // Mock Redis get operations
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return storage.get(key);
        }).when(valueOperations).get(anyString());

        // Mock Redis delete operations
        lenient().doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return storage.remove(key) != null;
        }).when(redisTemplate).delete(anyString());

        // Mock Redis keys operations
        lenient().doAnswer(invocation -> {
            String pattern = invocation.getArgument(0);
            return storage.keySet().stream()
                .filter(key -> matchesPattern(key, pattern))
                .collect(java.util.stream.Collectors.toSet());
        }).when(redisTemplate).keys(anyString());

        // Mock Redis delete collection
        lenient().doAnswer(invocation -> {
            Set<String> keys = invocation.getArgument(0);
            keys.forEach(storage::remove);
            return (long) keys.size();
        }).when(redisTemplate).delete(anyCollection());

        mfaService = new MfaServiceImpl(redisTemplate);
    }

    private boolean matchesPattern(String key, String pattern) {
        String regex = pattern.replace("*", ".*");
        return key.matches(regex);
    }

    // ==================== TOTP秘钥生成测试 ====================

    @Test
    @DisplayName("生成TOTP秘钥")
    void testGenerateTotpSecret() {
        // When
        String secret = mfaService.generateTotpSecret();

        // Then: 秘钥应该是Base32编码，长度为32个字符
        assertThat(secret).isNotNull();
        assertThat(secret).hasSize(32);
        assertThat(secret).matches("[A-Z2-7]+"); // Base32字符集
    }

    @Test
    @DisplayName("生成TOTP二维码URL")
    void testGenerateTotpQrCodeUrl() {
        // Given
        String secret = "JBSWY3DPEHPK3PXP";
        String issuer = "SmartCampus";

        // When
        String qrCodeUrl = mfaService.generateTotpQrCodeUrl(TEST_USERNAME, secret, issuer);

        // Then: 应该是标准的otpauth URL格式
        assertThat(qrCodeUrl).isNotNull();
        assertThat(qrCodeUrl).startsWith("otpauth://totp/");
        assertThat(qrCodeUrl).contains(TEST_USERNAME);
        assertThat(qrCodeUrl).contains("secret=" + secret);
        assertThat(qrCodeUrl).contains("issuer=" + issuer);
    }

    // ==================== TOTP验证码验证测试 ====================

    @Test
    @DisplayName("验证TOTP验证码 - 当前时间窗口")
    void testVerifyTotp_CurrentWindow() {
        // Given: 使用固定秘钥
        String secret = "JBSWY3DPEHPK3PXP";
        
        // 生成当前时间窗口的验证码
        String validCode = mfaService.generateCurrentTotp(secret);

        // When
        boolean isValid = mfaService.verifyTotp(secret, validCode);

        // Then: 应该验证通过
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("验证TOTP验证码 - 错误的验证码")
    void testVerifyTotp_InvalidCode() {
        // Given
        String secret = "JBSWY3DPEHPK3PXP";
        String invalidCode = "000000";

        // When
        boolean isValid = mfaService.verifyTotp(secret, invalidCode);

        // Then: 应该验证失败
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证TOTP验证码 - 无效格式")
    void testVerifyTotp_InvalidFormat() {
        // Given
        String secret = "JBSWY3DPEHPK3PXP";
        String invalidCode = "abc123";

        // When
        boolean isValid = mfaService.verifyTotp(secret, invalidCode);

        // Then: 应该验证失败
        assertThat(isValid).isFalse();
    }

    // ==================== MFA启用/禁用测试 ====================

    @Test
    @DisplayName("为用户启用MFA")
    void testEnableMfa() {
        // Given
        String secret = "JBSWY3DPEHPK3PXP";

        // When
        mfaService.enableMfa(TEST_USER_ID, secret);

        // Then: 验证存储到Redis
        verify(valueOperations).set(eq("mfa:secret:" + TEST_USER_ID), eq(secret), any());
        assertThat(storage.get("mfa:secret:" + TEST_USER_ID)).isEqualTo(secret);
    }

    @Test
    @DisplayName("为用户禁用MFA")
    void testDisableMfa() {
        // Given: 用户已启用MFA
        String secret = "JBSWY3DPEHPK3PXP";
        storage.put("mfa:secret:" + TEST_USER_ID, secret);

        // When
        mfaService.disableMfa(TEST_USER_ID);

        // Then: 验证从Redis删除
        assertThat(storage.get("mfa:secret:" + TEST_USER_ID)).isNull();
    }

    @Test
    @DisplayName("检查用户是否启用MFA - 已启用")
    void testIsMfaEnabled_True() {
        // Given: 用户已启用MFA
        String secret = "JBSWY3DPEHPK3PXP";
        storage.put("mfa:secret:" + TEST_USER_ID, secret);

        // When
        boolean isEnabled = mfaService.isMfaEnabled(TEST_USER_ID);

        // Then
        assertThat(isEnabled).isTrue();
    }

    @Test
    @DisplayName("检查用户是否启用MFA - 未启用")
    void testIsMfaEnabled_False() {
        // When
        boolean isEnabled = mfaService.isMfaEnabled(TEST_USER_ID);

        // Then
        assertThat(isEnabled).isFalse();
    }

    @Test
    @DisplayName("获取用户的MFA秘钥")
    void testGetMfaSecret() {
        // Given
        String secret = "JBSWY3DPEHPK3PXP";
        storage.put("mfa:secret:" + TEST_USER_ID, secret);

        // When
        String retrievedSecret = mfaService.getMfaSecret(TEST_USER_ID);

        // Then
        assertThat(retrievedSecret).isEqualTo(secret);
    }

    // ==================== 备用码测试 ====================

    @Test
    @DisplayName("生成备用码")
    void testGenerateBackupCodes() {
        // When
        List<String> backupCodes = mfaService.generateBackupCodes(TEST_USER_ID, 10);

        // Then: 应该生成10个备用码
        assertThat(backupCodes).hasSize(10);
        
        // 每个备用码应该是8位数字
        backupCodes.forEach(code -> {
            assertThat(code).matches("\\d{8}");
        });

        // 备用码应该各不相同
        assertThat(backupCodes).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("使用备用码 - 有效")
    void testVerifyBackupCode_Valid() {
        // Given: 生成备用码
        List<String> backupCodes = mfaService.generateBackupCodes(TEST_USER_ID, 5);
        String validCode = backupCodes.get(0);

        // When: 使用第一个备用码
        boolean isValid = mfaService.verifyBackupCode(TEST_USER_ID, validCode);

        // Then: 应该验证通过
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("使用备用码 - 无效")
    void testVerifyBackupCode_Invalid() {
        // Given: 生成备用码
        mfaService.generateBackupCodes(TEST_USER_ID, 5);
        String invalidCode = "99999999";

        // When
        boolean isValid = mfaService.verifyBackupCode(TEST_USER_ID, invalidCode);

        // Then: 应该验证失败
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("使用备用码 - 只能使用一次")
    void testVerifyBackupCode_OneTimeUse() {
        // Given
        List<String> backupCodes = mfaService.generateBackupCodes(TEST_USER_ID, 5);
        String code = backupCodes.get(0);

        // When: 第一次使用
        boolean firstUse = mfaService.verifyBackupCode(TEST_USER_ID, code);
        
        // Then: 第一次应该成功
        assertThat(firstUse).isTrue();

        // When: 第二次使用相同的备用码
        boolean secondUse = mfaService.verifyBackupCode(TEST_USER_ID, code);

        // Then: 第二次应该失败
        assertThat(secondUse).isFalse();
    }

    @Test
    @DisplayName("获取剩余备用码数量")
    void testGetRemainingBackupCodesCount() {
        // Given: 生成5个备用码
        List<String> codes = mfaService.generateBackupCodes(TEST_USER_ID, 5);

        // When: 检查初始数量
        int initialCount = mfaService.getRemainingBackupCodesCount(TEST_USER_ID);

        // Then: 应该有5个
        assertThat(initialCount).isEqualTo(5);

        // When: 使用一个备用码
        mfaService.verifyBackupCode(TEST_USER_ID, codes.get(0));
        int afterUseCount = mfaService.getRemainingBackupCodesCount(TEST_USER_ID);

        // Then: 剩余4个
        assertThat(afterUseCount).isEqualTo(4);
    }

    // ==================== 完整流程测试 ====================

    @Test
    @DisplayName("完整的MFA设置流程")
    void testCompleteMfaSetupFlow() {
        // 1. 生成秘钥
        String secret = mfaService.generateTotpSecret();
        assertThat(secret).isNotNull();

        // 2. 生成二维码URL
        String qrCodeUrl = mfaService.generateTotpQrCodeUrl(TEST_USERNAME, secret, "SmartCampus");
        assertThat(qrCodeUrl).contains(secret);

        // 3. 用户扫码后，验证TOTP
        String totpCode = mfaService.generateCurrentTotp(secret);
        boolean isValid = mfaService.verifyTotp(secret, totpCode);
        assertThat(isValid).isTrue();

        // 4. 验证通过后，启用MFA
        mfaService.enableMfa(TEST_USER_ID, secret);
        assertThat(mfaService.isMfaEnabled(TEST_USER_ID)).isTrue();

        // 5. 生成备用码
        List<String> backupCodes = mfaService.generateBackupCodes(TEST_USER_ID, 10);
        assertThat(backupCodes).hasSize(10);
    }
}
