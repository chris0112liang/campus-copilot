package com.smartcampus.feedback.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.feedback.config.FeedbackTestConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.*;

/**
 * 加密服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootTest
@Import(FeedbackTestConfig.class)
@ActiveProfiles("test")
@DisplayName("加密服务测试")
class EncryptionServiceTest {

    @Autowired
    private EncryptionService encryptionService;

    @Test
    @DisplayName("加密和解密 - 成功")
    void testEncryptAndDecrypt_Success() {
        // Given
        String plainText = "这是需要加密的敏感信息";

        // When
        String encrypted = encryptionService.encrypt(plainText);
        String decrypted = encryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotNull();
        assertThat(encrypted).isNotEqualTo(plainText);
        assertThat(decrypted).isEqualTo(plainText);
    }

    @Test
    @DisplayName("加密空字符串 - 返回原值")
    void testEncrypt_EmptyString() {
        // Given
        String emptyString = "";

        // When
        String encrypted = encryptionService.encrypt(emptyString);

        // Then
        assertThat(encrypted).isEmpty();
    }

    @Test
    @DisplayName("加密null - 返回null")
    void testEncrypt_Null() {
        // When
        String encrypted = encryptionService.encrypt(null);

        // Then
        assertThat(encrypted).isNull();
    }

    @Test
    @DisplayName("加密长文本 - 成功")
    void testEncrypt_LongText() {
        // Given
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longText.append("这是一段很长的文本，用于测试加密服务对长文本的处理能力。");
        }
        String plainText = longText.toString();

        // When
        String encrypted = encryptionService.encrypt(plainText);
        String decrypted = encryptionService.decrypt(encrypted);

        // Then
        assertThat(encrypted).isNotNull();
        assertThat(decrypted).isEqualTo(plainText);
        assertThat(decrypted).hasSize(plainText.length());
    }

    @Test
    @DisplayName("解密无效密文 - 抛出异常")
    void testDecrypt_InvalidCipherText() {
        // Given
        String invalidCipherText = "这不是有效的Base64密文";

        // When & Then
        assertThatThrownBy(() -> encryptionService.decrypt(invalidCipherText))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("解密失败");
    }

    @Test
    @DisplayName("加密特殊字符 - 成功")
    void testEncrypt_SpecialCharacters() {
        // Given
        String specialChars = "特殊字符测试：!@#$%^&*()_+-=[]{}|;':\",./<>?\\n\\t中文😀";

        // When
        String encrypted = encryptionService.encrypt(specialChars);
        String decrypted = encryptionService.decrypt(encrypted);

        // Then
        assertThat(decrypted).isEqualTo(specialChars);
    }
}
