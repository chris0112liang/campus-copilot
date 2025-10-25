package com.smartcampus.integration.payment.wechat;
import com.smartcampus.integration.BaseTest;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 微信支付签名工具测试
 * 
 * @author BaSui
 * @date 2025-10-20
 */
@DisplayName("微信支付签名工具测试")
class WechatPaySignatureUtilTest extends BaseTest {

    @Test
    @DisplayName("测试1：生成随机字符串 - 长度32")
    void testGenerateNonceStr_Length32() {
        // Act
        String nonceStr = WechatPaySignatureUtil.generateNonceStr(32);

        // Assert
        assertNotNull(nonceStr);
        assertEquals(32, nonceStr.length());
        assertTrue(nonceStr.matches("[A-Za-z0-9]+"), "应该只包含字母和数字");
    }

    @Test
    @DisplayName("测试2：生成随机字符串 - 每次不同")
    void testGenerateNonceStr_Different() {
        // Act
        String nonceStr1 = WechatPaySignatureUtil.generateNonceStr(32);
        String nonceStr2 = WechatPaySignatureUtil.generateNonceStr(32);

        // Assert
        assertNotEquals(nonceStr1, nonceStr2, "每次生成应该不同");
    }

    @Test
    @DisplayName("测试3：SHA256withRSA签名 - 签名成功")
    void testSignSHA256withRSA_Success() throws Exception {
        // Arrange - 生成测试用的密钥对
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        PrivateKey privateKey = keyPair.getPrivate();
        
        String data = "test_data_for_signature";

        // Act
        String signature = WechatPaySignatureUtil.signSHA256withRSA(data, privateKey);

        // Assert
        assertNotNull(signature);
        assertFalse(signature.isEmpty());
        assertTrue(signature.length() > 100, "RSA签名长度应该足够长");
    }

    @Test
    @DisplayName("测试4：SHA256withRSA签名验证 - 验证成功")
    void testVerifySHA256withRSA_Success() throws Exception {
        // Arrange
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        PrivateKey privateKey = keyPair.getPrivate();
        PublicKey publicKey = keyPair.getPublic();
        
        String data = "test_data_for_verification";
        String signature = WechatPaySignatureUtil.signSHA256withRSA(data, privateKey);

        // Act
        boolean isValid = WechatPaySignatureUtil.verifySHA256withRSA(data, signature, publicKey);

        // Assert
        assertTrue(isValid, "签名验证应该通过");
    }

    @Test
    @DisplayName("测试5：SHA256withRSA签名验证 - 数据被篡改")
    void testVerifySHA256withRSA_DataTampered() throws Exception {
        // Arrange
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        PrivateKey privateKey = keyPair.getPrivate();
        PublicKey publicKey = keyPair.getPublic();
        
        String originalData = "original_data";
        String signature = WechatPaySignatureUtil.signSHA256withRSA(originalData, privateKey);
        String tamperedData = "tampered_data";

        // Act
        boolean isValid = WechatPaySignatureUtil.verifySHA256withRSA(tamperedData, signature, publicKey);

        // Assert
        assertFalse(isValid, "数据被篡改后签名验证应该失败");
    }

    @Test
    @DisplayName("测试6：构建JSAPI支付签名串")
    void testBuildJsapiSignString() {
        // Arrange
        String appId = "wx1234567890";
        long timestamp = 1234567890L;
        String nonceStr = "random_nonce_str";
        String prepayId = "wx_prepay_id_123456";

        // Act
        String signString = WechatPaySignatureUtil.buildJsapiSignString(
            appId, timestamp, nonceStr, prepayId
        );

        // Assert
        assertNotNull(signString);
        assertTrue(signString.contains(appId));
        assertTrue(signString.contains(String.valueOf(timestamp)));
        assertTrue(signString.contains(nonceStr));
        assertTrue(signString.contains("prepay_id=" + prepayId));
    }

    @Test
    @DisplayName("测试7：构建APP支付签名串")
    void testBuildAppSignString() {
        // Arrange
        String appId = "wx1234567890";
        String mchId = "1234567890";
        long timestamp = 1234567890L;
        String nonceStr = "random_nonce_str";
        String prepayId = "wx_prepay_id_123456";

        // Act
        String signString = WechatPaySignatureUtil.buildAppSignString(
            appId, mchId, timestamp, nonceStr, prepayId
        );

        // Assert
        assertNotNull(signString);
        assertTrue(signString.contains(appId));
        assertTrue(signString.contains(mchId));
        assertTrue(signString.contains(String.valueOf(timestamp)));
        assertTrue(signString.contains(nonceStr));
        assertTrue(signString.contains(prepayId));
    }

    @Test
    @DisplayName("测试8：AES-256-GCM解密 - 解密成功")
    void testDecryptAES256GCM_Success() {
        // Arrange
        String apiV3Key = "test1234567890123456789012345678"; // 32字节
        String plaintext = "Hello, WeChat Pay!";
        
        // 先加密
        byte[] associatedData = "associated_data".getBytes(StandardCharsets.UTF_8);
        byte[] nonce = "123456789012".getBytes(StandardCharsets.UTF_8);
        String ciphertext = WechatPaySignatureUtil.encryptAES256GCM(
            plaintext, apiV3Key, associatedData, nonce
        );

        // Act - 解密
        String decrypted = WechatPaySignatureUtil.decryptAES256GCM(
            ciphertext, apiV3Key, associatedData, nonce
        );

        // Assert
        assertEquals(plaintext, decrypted);
    }

    @Test
    @DisplayName("测试9：AES-256-GCM解密 - 密钥错误")
    void testDecryptAES256GCM_WrongKey() {
        // Arrange
        String correctKey = "test1234567890123456789012345678";
        String wrongKey = "wrong1234567890123456789012345678";
        String plaintext = "Hello, WeChat Pay!";
        
        byte[] associatedData = "associated_data".getBytes(StandardCharsets.UTF_8);
        byte[] nonce = "123456789012".getBytes(StandardCharsets.UTF_8);
        String ciphertext = WechatPaySignatureUtil.encryptAES256GCM(
            plaintext, correctKey, associatedData, nonce
        );

        // Act & Assert - 使用错误的密钥解密应该抛出异常
        assertThrows(Exception.class, () -> {
            WechatPaySignatureUtil.decryptAES256GCM(
                ciphertext, wrongKey, associatedData, nonce
            );
        });
    }

    @Test
    @DisplayName("测试10：Base64编码解码")
    void testBase64EncodeDecode() {
        // Arrange
        String original = "微信支付 WeChat Pay 测试数据 123!@#";
        
        // Act
        String encoded = WechatPaySignatureUtil.base64Encode(original.getBytes(StandardCharsets.UTF_8));
        byte[] decoded = WechatPaySignatureUtil.base64Decode(encoded);
        String result = new String(decoded, StandardCharsets.UTF_8);

        // Assert
        assertEquals(original, result);
    }
}
