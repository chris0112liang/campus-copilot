package com.smartcampus.system.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 配置加密服务测试
 * 
 * <p>TDD测试用例：
 * <ul>
 *   <li>加密功能：明文 -> ENC(密文)</li>
 *   <li>解密功能：ENC(密文) -> 明文</li>
 *   <li>自动识别：未加密的值原样返回</li>
 *   <li>随机IV：每次加密结果不同，但解密结果相同</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("配置加密服务测试")
class ConfigEncryptionServiceTest {

    @Autowired
    private ConfigEncryptionService encryptionService;

    private String plainText;

    @BeforeEach
    public void setUp() {
        plainText = "password123";
    }

    @Test
    @DisplayName("测试加密功能 - 加密后不等于明文且以ENC(开头")
    void testEncryptConfig() {
        // When
        String encrypted = encryptionService.encrypt(plainText);
        
        // Then
        assertNotNull(encrypted, "加密结果不应为null");
        assertNotEquals(plainText, encrypted, "加密后的值不应等于明文");
        assertTrue(encrypted.startsWith("ENC("), "加密值应以ENC(开头");
        assertTrue(encrypted.endsWith(")"), "加密值应以)结尾");
    }

    @Test
    @DisplayName("测试解密功能 - 解密后等于原始明文")
    void testDecryptConfig() {
        // Given
        String encrypted = encryptionService.encrypt(plainText);
        
        // When
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertEquals(plainText, decrypted, "解密后应恢复原始明文");
    }

    @Test
    @DisplayName("测试解密非加密值 - 原样返回")
    void testDecryptNonEncryptedValue() {
        // Given
        String normalValue = "normalValue";
        
        // When
        String result = encryptionService.decrypt(normalValue);
        
        // Then
        assertEquals(normalValue, result, "非加密值应原样返回");
    }

    @Test
    @DisplayName("测试随机IV - 每次加密结果不同但解密结果相同")
    void testEncryptionWithRandomIV() {
        // When
        String encrypted1 = encryptionService.encrypt(plainText);
        String encrypted2 = encryptionService.encrypt(plainText);
        
        // Then
        assertNotEquals(encrypted1, encrypted2, 
            "使用随机IV，每次加密结果应不同");
        
        // But
        assertEquals(plainText, encryptionService.decrypt(encrypted1), 
            "第一次加密的值应能正确解密");
        assertEquals(plainText, encryptionService.decrypt(encrypted2), 
            "第二次加密的值应能正确解密");
    }

    @Test
    @DisplayName("测试isEncrypted - 正确识别加密值")
    void testIsEncrypted() {
        // Given
        String encrypted = encryptionService.encrypt(plainText);
        String nonEncrypted = "normalValue";
        
        // Then
        assertTrue(encryptionService.isEncrypted(encrypted), 
            "应识别出加密值");
        assertFalse(encryptionService.isEncrypted(nonEncrypted), 
            "应识别出非加密值");
        assertFalse(encryptionService.isEncrypted(null), 
            "null应被识别为非加密值");
    }

    @Test
    @DisplayName("测试加密空字符串")
    void testEncryptEmptyString() {
        // Given
        String emptyString = "";
        
        // When
        String encrypted = encryptionService.encrypt(emptyString);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertEquals(emptyString, decrypted, "空字符串加密解密后应保持不变");
    }

    @Test
    @DisplayName("测试加密长字符串")
    void testEncryptLongString() {
        // Given
        String longText = "This is a very long password with many characters " +
                         "including special symbols like !@#$%^&*() and numbers 123456";
        
        // When
        String encrypted = encryptionService.encrypt(longText);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertEquals(longText, decrypted, "长字符串加密解密后应保持不变");
    }

    @Test
    @DisplayName("测试加密特殊字符")
    void testEncryptSpecialCharacters() {
        // Given
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?`~";
        
        // When
        String encrypted = encryptionService.encrypt(specialChars);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertEquals(specialChars, decrypted, "特殊字符加密解密后应保持不变");
    }

    @Test
    @DisplayName("测试加密中文")
    void testEncryptChinese() {
        // Given
        String chinese = "中文密码测试123";
        
        // When
        String encrypted = encryptionService.encrypt(chinese);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertEquals(chinese, decrypted, "中文加密解密后应保持不变");
    }

    @Test
    @DisplayName("测试解密无效格式 - 应抛出异常")
    void testDecryptInvalidFormat() {
        // Given
        String invalidFormat = "ENC(invalid_base64!@#$)";
        
        // Then
        assertThrows(RuntimeException.class, () -> {
            encryptionService.decrypt(invalidFormat);
        }, "解密无效格式应抛出异常");
    }
}
