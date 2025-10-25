package com.smartcampus.auth.service;

import java.util.List;

/**
 * MFA多因素认证服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 提供TOTP（基于时间的一次性密码）和备用码功能
 */
public interface MfaService {

    /**
     * 生成TOTP秘钥（Base32编码）
     *
     * @return 32位Base32编码的秘钥
     */
    String generateTotpSecret();

    /**
     * 生成TOTP二维码URL（用于Google Authenticator等App扫码）
     *
     * @param username 用户名
     * @param secret TOTP秘钥
     * @param issuer 发行者（应用名称）
     * @return otpauth://totp/ 格式的URL
     */
    String generateTotpQrCodeUrl(String username, String secret, String issuer);

    /**
     * 生成当前时间窗口的TOTP验证码（用于测试）
     *
     * @param secret TOTP秘钥
     * @return 6位数字验证码
     */
    String generateCurrentTotp(String secret);

    /**
     * 验证TOTP验证码
     *
     * @param secret TOTP秘钥
     * @param code 用户输入的6位验证码
     * @return 是否验证通过
     */
    boolean verifyTotp(String secret, String code);

    /**
     * 为用户启用MFA
     *
     * @param userId 用户ID
     * @param secret TOTP秘钥
     */
    void enableMfa(Long userId, String secret);

    /**
     * 为用户禁用MFA
     *
     * @param userId 用户ID
     */
    void disableMfa(Long userId);

    /**
     * 检查用户是否启用了MFA
     *
     * @param userId 用户ID
     * @return 是否启用
     */
    boolean isMfaEnabled(Long userId);

    /**
     * 获取用户的MFA秘钥
     *
     * @param userId 用户ID
     * @return TOTP秘钥，未启用返回null
     */
    String getMfaSecret(Long userId);

    /**
     * 生成备用码
     *
     * @param userId 用户ID
     * @param count 生成数量
     * @return 备用码列表
     */
    List<String> generateBackupCodes(Long userId, int count);

    /**
     * 验证备用码
     *
     * @param userId 用户ID
     * @param code 备用码
     * @return 是否验证通过（备用码只能使用一次）
     */
    boolean verifyBackupCode(Long userId, String code);

    /**
     * 获取剩余备用码数量
     *
     * @param userId 用户ID
     * @return 剩余数量
     */
    int getRemainingBackupCodesCount(Long userId);
}
