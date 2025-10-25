package com.smartcampus.auth.oauth2.util;

import com.nimbusds.jose.jwk.RSAKey;
import lombok.experimental.UtilityClass;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * JWT密钥对工具类
 * 
 * <p>用于OAuth2 Authorization Server生成RSA密钥对</p>
 * <p>从 smart-campus-auth-center 迁移</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@UtilityClass
public class Jwks {

    /**
     * 生成RSA密钥对（用于JWT签名）
     * 
     * @return RSAKey 包含公钥和私钥的密钥对
     */
    public RSAKey generateRsa() {
        KeyPair keyPair = generateRsaKey();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        return new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(UUID.randomUUID().toString())
                .build();
    }

    /**
     * 生成RSA密钥对（2048位）
     * 
     * @return KeyPair RSA密钥对
     * @throws IllegalStateException 如果无法创建密钥对
     */
    private KeyPair generateRsaKey() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("无法创建RSA密钥对", ex);
        }
    }
}
