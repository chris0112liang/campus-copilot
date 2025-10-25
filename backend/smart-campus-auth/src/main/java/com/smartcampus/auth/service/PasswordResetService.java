package com.smartcampus.auth.service;

/**
 * 密码重置服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 忘记密码/找回密码功能
 */
public interface PasswordResetService {

    /**
     * 发送密码重置验证码
     *
     * @param username 用户名
     * @param channel 发送渠道（email/sms）
     * @return 发送成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 用户不存在或发送频率超限
     */
    boolean sendResetCode(String username, String channel);

    /**
     * 验证重置验证码
     *
     * @param username 用户名
     * @param code 验证码
     * @return 验证通过返回 true
     */
    boolean verifyResetCode(String username, String code);

    /**
     * 重置密码
     *
     * @param username 用户名
     * @param code 验证码
     * @param newPassword 新密码
     * @return 重置成功返回 true
     * @throws com.smartcampus.common.core.exception.BusinessException 验证码错误或密码不符合策略
     */
    boolean resetPassword(String username, String code, String newPassword);

    /**
     * 生成密码重置链接（邮箱场景）
     *
     * @param username 用户名
     * @return 重置链接（包含token）
     * @throws com.smartcampus.common.core.exception.BusinessException 用户不存在
     */
    String generateResetLink(String username);

    /**
     * 验证重置链接Token
     *
     * @param token 重置Token
     * @return 用户名，Token无效返回 null
     */
    String verifyResetToken(String token);
}
