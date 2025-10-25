package com.smartcampus.feedback.service;

/**
 * 加密服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface EncryptionService {

    /**
     * 加密文本
     *
     * @param plainText 明文
     * @return 密文（Base64编码）
     */
    String encrypt(String plainText);

    /**
     * 解密文本
     *
     * @param cipherText 密文（Base64编码）
     * @return 明文
     */
    String decrypt(String cipherText);
}
