package com.smartcampus.system.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 配置加密服务
 * 
 * <p>使用AES-256-CBC加密敏感配置：
 * <ul>
 *   <li>算法：AES-256</li>
 *   <li>模式：CBC（密码块链接）</li>
 *   <li>填充：PKCS5Padding</li>
 *   <li>IV：随机生成（提高安全性）</li>
 *   <li>格式：ENC(base64(iv+密文))</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@Slf4j
public class ConfigEncryptionService {

    /**
     * 加密密钥（32字节=256位）
     * 生产环境应从环境变量读取
     */
    @Value("${config.encryption.key:SMART_CAMPUS_CONFIG_KEY_2025}")
    private String secretKeyStr;

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static final String PREFIX = "ENC(";
    private static final String SUFFIX = ")";
    private static final int IV_SIZE = 16; // AES块大小

    /**
     * 加密配置值
     *
     * @param plainText 明文
     * @return 加密值，格式：ENC(base64(iv+密文))
     */
    public String encrypt(String plainText) {
        if (plainText == null) {
            return null;
        }

        try {
            // 1. 生成随机IV
            byte[] iv = generateIV();

            // 2. 准备密钥
            SecretKey secretKey = getSecretKey();

            // 3. 初始化加密器
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            // 4. 加密
            byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] encryptedBytes = cipher.doFinal(plainBytes);

            // 5. 合并IV和密文
            byte[] combined = new byte[IV_SIZE + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, IV_SIZE);
            System.arraycopy(encryptedBytes, 0, combined, IV_SIZE, encryptedBytes.length);

            // 6. Base64编码并添加前缀
            String encoded = Base64.getEncoder().encodeToString(combined);
            return PREFIX + encoded + SUFFIX;

        } catch (Exception e) {
            log.error("配置加密失败", e);
            throw new RuntimeException("配置加密失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解密配置值
     *
     * @param encryptedText 加密值
     * @return 明文，如果不是加密值则原样返回
     */
    public String decrypt(String encryptedText) {
        if (!isEncrypted(encryptedText)) {
            return encryptedText;
        }

        try {
            // 1. 移除前缀后缀
            String base64Str = encryptedText.substring(PREFIX.length(), 
                                                      encryptedText.length() - SUFFIX.length());

            // 2. Base64解码
            byte[] combined = Base64.getDecoder().decode(base64Str);

            // 3. 分离IV和密文
            byte[] iv = new byte[IV_SIZE];
            byte[] encryptedBytes = new byte[combined.length - IV_SIZE];
            System.arraycopy(combined, 0, iv, 0, IV_SIZE);
            System.arraycopy(combined, IV_SIZE, encryptedBytes, 0, encryptedBytes.length);

            // 4. 准备密钥
            SecretKey secretKey = getSecretKey();

            // 5. 初始化解密器
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            // 6. 解密
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);

        } catch (Exception e) {
            log.error("配置解密失败: {}", encryptedText, e);
            throw new RuntimeException("配置解密失败: " + e.getMessage(), e);
        }
    }

    /**
     * 判断是否为加密值
     *
     * @param value 值
     * @return true-加密值，false-明文
     */
    public boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX) && value.endsWith(SUFFIX);
    }

    /**
     * 生成随机IV
     */
    private byte[] generateIV() {
        byte[] iv = new byte[IV_SIZE];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);
        return iv;
    }

    /**
     * 获取密钥
     * 
     * <p>将字符串密钥转换为32字节密钥
     */
    private SecretKey getSecretKey() {
        byte[] keyBytes = new byte[32]; // 256位
        byte[] sourceBytes = secretKeyStr.getBytes(StandardCharsets.UTF_8);
        
        // 填充或截断到32字节
        int copyLength = Math.min(sourceBytes.length, 32);
        System.arraycopy(sourceBytes, 0, keyBytes, 0, copyLength);
        
        return new SecretKeySpec(keyBytes, KEY_ALGORITHM);
    }
}
