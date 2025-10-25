package com.smartcampus.common.util.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * AES-256-GCM 加密工具类
 * 
 * 用于敏感数据加密（手机号、身份证号、邮箱等）
 * 
 * 特性：
 * - 使用AES-256-GCM算法（带认证的加密模式）
 * - 每次加密使用随机IV（初始化向量）
 * - 防篡改（GCM模式自带消息认证）
 * - 密钥从配置文件读取（生产环境从环境变量读取）
 * 
 * @author BaSui
 * @date 2025-10-25
 */
@Slf4j
@Component
public class AesEncryptor {

    /**
     * 加密密钥（从配置文件读取，生产环境必须从环境变量读取）
     * 必须是32字节（256位）
     * 支持两个配置key：aes.secret.key（优先）和 security.encryption.key（兼容）
     */
    @Value("${aes.secret.key:${security.encryption.key:smart-campus-aes-256-key-32bytes!!}}")
    private String encryptionKey;

    /**
     * 算法名称
     */
    private static final String ALGORITHM = "AES/GCM/NoPadding";

    /**
     * GCM认证标签长度（位）
     */
    private static final int GCM_TAG_LENGTH = 128;

    /**
     * IV长度（字节）
     */
    private static final int IV_LENGTH = 12;

    /**
     * 加密明文
     * 
     * @param plainText 明文
     * @return 加密后的Base64字符串（格式：IV + 密文）
     */
    public String encrypt(String plainText) {
        if (!StringUtils.hasText(plainText)) {
            return plainText;
        }

        try {
            // 1. 生成随机IV
            byte[] iv = new byte[IV_LENGTH];
            SecureRandom secureRandom = new SecureRandom();
            secureRandom.nextBytes(iv);

            // 2. 初始化Cipher
            SecretKeySpec keySpec = new SecretKeySpec(
                encryptionKey.getBytes(StandardCharsets.UTF_8), 
                "AES"
            );
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);

            // 3. 加密
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // 4. 拼接 IV + 密文
            byte[] result = new byte[IV_LENGTH + cipherText.length];
            System.arraycopy(iv, 0, result, 0, IV_LENGTH);
            System.arraycopy(cipherText, 0, result, IV_LENGTH, cipherText.length);

            // 5. Base64编码
            return Base64.getEncoder().encodeToString(result);

        } catch (Exception e) {
            log.error("AES加密失败: plainText={}", maskSensitiveData(plainText), e);
            throw new RuntimeException("数据加密失败", e);
        }
    }

    /**
     * 解密密文
     * 
     * @param encryptedText 加密后的Base64字符串
     * @return 明文
     */
    public String decrypt(String encryptedText) {
        if (!StringUtils.hasText(encryptedText)) {
            return encryptedText;
        }

        try {
            // 1. Base64解码
            byte[] decoded = Base64.getDecoder().decode(encryptedText);

            // 2. 提取IV和密文
            byte[] iv = Arrays.copyOfRange(decoded, 0, IV_LENGTH);
            byte[] cipherText = Arrays.copyOfRange(decoded, IV_LENGTH, decoded.length);

            // 3. 初始化Cipher
            SecretKeySpec keySpec = new SecretKeySpec(
                encryptionKey.getBytes(StandardCharsets.UTF_8), 
                "AES"
            );
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);

            // 4. 解密
            byte[] plainText = cipher.doFinal(cipherText);

            return new String(plainText, StandardCharsets.UTF_8);

        } catch (Exception e) {
            log.error("AES解密失败: encryptedText={}", maskSensitiveData(encryptedText), e);
            throw new RuntimeException("数据解密失败", e);
        }
    }

    /**
     * 批量加密
     * 
     * @param plainTexts 明文数组
     * @return 密文数组
     */
    public String[] encryptBatch(String[] plainTexts) {
        if (plainTexts == null || plainTexts.length == 0) {
            return plainTexts;
        }

        String[] encrypted = new String[plainTexts.length];
        for (int i = 0; i < plainTexts.length; i++) {
            encrypted[i] = encrypt(plainTexts[i]);
        }

        return encrypted;
    }

    /**
     * 批量解密
     * 
     * @param encryptedTexts 密文数组
     * @return 明文数组
     */
    public String[] decryptBatch(String[] encryptedTexts) {
        if (encryptedTexts == null || encryptedTexts.length == 0) {
            return encryptedTexts;
        }

        String[] decrypted = new String[encryptedTexts.length];
        for (int i = 0; i < encryptedTexts.length; i++) {
            decrypted[i] = decrypt(encryptedTexts[i]);
        }

        return decrypted;
    }

    /**
     * 掩码敏感数据（用于日志输出）
     * 
     * @param data 敏感数据
     * @return 掩码后的数据
     */
    private String maskSensitiveData(String data) {
        if (!StringUtils.hasText(data) || data.length() <= 4) {
            return "***";
        }

        return data.substring(0, 2) + "***" + data.substring(data.length() - 2);
    }

    /**
     * 生成随机密钥（仅用于测试，生产环境不使用）
     * 
     * @return 32字节Base64编码的密钥
     */
    public static String generateKey() throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256, new SecureRandom());
        SecretKey secretKey = keyGen.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * 验证密钥格式
     * 
     * @return true-密钥格式正确, false-密钥格式错误
     */
    public boolean validateKey() {
        try {
            byte[] keyBytes = encryptionKey.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length != 32) {
                log.error("加密密钥长度错误: expected=32, actual={}", keyBytes.length);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("加密密钥验证失败", e);
            return false;
        }
    }
}
