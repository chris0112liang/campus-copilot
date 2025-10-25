package com.smartcampus.integration.payment.wechat;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;
import java.util.Random;

/**
 * 微信支付签名工具类
 * 
 * <p>提供微信支付所需的签名生成、验证、加密、解密等功能</p>
 * 
 * <ul>
 *   <li>SHA256withRSA签名和验证</li>
 *   <li>AES-256-GCM加密和解密（用于回调通知）</li>
 *   <li>随机字符串生成</li>
 *   <li>Base64编码解码</li>
 * </ul>
 * 
 * @author BaSui
 * @date 2025-10-20
 */
@Slf4j
public class WechatPaySignatureUtil {

    @SuppressWarnings("unused") // 预留常量，后续版本可能使用
    private static final String SIGN_TYPE_RSA = "RSA";
    private static final String SIGN_ALGORITHM = "SHA256withRSA";
    private static final String AES_ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    @SuppressWarnings("unused") // 预留常量，后续版本可能使用
    private static final String CHARSET = "UTF-8";

    /**
     * 生成随机字符串（用于nonceStr）
     *
     * @param length 字符串长度
     * @return 随机字符串（包含大小写字母和数字）
     */
    public static String generateNonceStr(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 使用SHA256withRSA算法签名
     *
     * @param data 待签名数据
     * @param privateKey 商户私钥
     * @return Base64编码的签名字符串
     */
    public static String signSHA256withRSA(String data, PrivateKey privateKey) {
        try {
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signBytes);
        } catch (Exception e) {
            log.error("SHA256withRSA签名失败", e);
            throw new RuntimeException("签名失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证SHA256withRSA签名
     *
     * @param data 原始数据
     * @param sign Base64编码的签名
     * @param publicKey 公钥
     * @return 验证是否通过
     */
    public static boolean verifySHA256withRSA(String data, String sign, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance(SIGN_ALGORITHM);
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signBytes = Base64.getDecoder().decode(sign);
            return signature.verify(signBytes);
        } catch (Exception e) {
            log.error("SHA256withRSA签名验证失败", e);
            return false;
        }
    }

    /**
     * 构建JSAPI支付签名串
     *
     * <p>签名串格式：appId\n时间戳\n随机字符串\nprepay_id=xxx\n</p>
     *
     * @param appId 应用ID
     * @param timestamp 时间戳（秒）
     * @param nonceStr 随机字符串
     * @param prepayId 预支付ID
     * @return 待签名字符串
     */
    public static String buildJsapiSignString(String appId, long timestamp, 
                                              String nonceStr, String prepayId) {
        return appId + "\n"
                + timestamp + "\n"
                + nonceStr + "\n"
                + "prepay_id=" + prepayId + "\n";
    }

    /**
     * 构建APP支付签名串
     *
     * <p>签名串格式：appid\npartnerid\nprepayid\npackage\nnoncestr\ntimestamp\n</p>
     *
     * @param appId 应用ID
     * @param mchId 商户号
     * @param timestamp 时间戳（秒）
     * @param nonceStr 随机字符串
     * @param prepayId 预支付ID
     * @return 待签名字符串
     */
    public static String buildAppSignString(String appId, String mchId, long timestamp,
                                           String nonceStr, String prepayId) {
        return appId + "\n"
                + mchId + "\n"
                + prepayId + "\n"
                + "Sign=WXPay\n"
                + nonceStr + "\n"
                + timestamp + "\n";
    }

    /**
     * AES-256-GCM加密（用于测试）
     *
     * @param plaintext 明文
     * @param apiV3Key API v3密钥（32字节）
     * @param associatedData 附加数据
     * @param nonce 随机串（12字节）
     * @return Base64编码的密文
     */
    public static String encryptAES256GCM(String plaintext, String apiV3Key, 
                                         byte[] associatedData, byte[] nonce) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, parameterSpec);
            cipher.updateAAD(associatedData);
            
            byte[] ciphertextBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(ciphertextBytes);
        } catch (Exception e) {
            log.error("AES-256-GCM加密失败", e);
            throw new RuntimeException("加密失败: " + e.getMessage(), e);
        }
    }

    /**
     * AES-256-GCM解密
     *
     * <p>微信支付回调通知使用AEAD_AES_256_GCM算法加密敏感信息</p>
     *
     * @param ciphertext Base64编码的密文
     * @param apiV3Key API v3密钥（32字节）
     * @param associatedData 附加数据
     * @param nonce 随机串（12字节）
     * @return 解密后的明文
     */
    public static String decryptAES256GCM(String ciphertext, String apiV3Key,
                                         byte[] associatedData, byte[] nonce) {
        try {
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
            
            cipher.init(Cipher.DECRYPT_MODE, keySpec, parameterSpec);
            cipher.updateAAD(associatedData);
            
            byte[] ciphertextBytes = Base64.getDecoder().decode(ciphertext);
            byte[] plaintextBytes = cipher.doFinal(ciphertextBytes);
            return new String(plaintextBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("AES-256-GCM解密失败", e);
            throw new RuntimeException("解密失败: " + e.getMessage(), e);
        }
    }

    /**
     * Base64编码
     *
     * @param data 原始数据
     * @return Base64编码字符串
     */
    public static String base64Encode(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }

    /**
     * Base64解码
     *
     * @param encodedData Base64编码字符串
     * @return 解码后的字节数组
     */
    public static byte[] base64Decode(String encodedData) {
        return Base64.getDecoder().decode(encodedData);
    }

    /**
     * 构建请求签名串（用于API调用）
     *
     * <p>签名串格式：HTTP方法\nURL\n时间戳\n随机字符串\n请求体\n</p>
     *
     * @param method HTTP方法（GET/POST等）
     * @param url 请求URL路径
     * @param timestamp 时间戳（秒）
     * @param nonceStr 随机字符串
     * @param body 请求体（GET请求为空字符串）
     * @return 待签名字符串
     */
    public static String buildRequestSignString(String method, String url, long timestamp,
                                               String nonceStr, String body) {
        return method + "\n"
                + url + "\n"
                + timestamp + "\n"
                + nonceStr + "\n"
                + body + "\n";
    }

    /**
     * 构建Authorization header
     *
     * @param mchId 商户号
     * @param serialNo 证书序列号
     * @param nonceStr 随机字符串
     * @param timestamp 时间戳
     * @param signature 签名
     * @return Authorization header值
     */
    public static String buildAuthorizationHeader(String mchId, String serialNo,
                                                 String nonceStr, long timestamp, 
                                                 String signature) {
        return String.format(
            "WECHATPAY2-SHA256-RSA2048 mchid=\"%s\",nonce_str=\"%s\",signature=\"%s\",timestamp=\"%d\",serial_no=\"%s\"",
            mchId, nonceStr, signature, timestamp, serialNo
        );
    }
}
