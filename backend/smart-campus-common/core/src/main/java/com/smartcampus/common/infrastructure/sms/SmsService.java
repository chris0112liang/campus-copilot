package com.smartcampus.common.infrastructure.sms;

/**
 * 短信服务接口
 *
 * @author BaSui
 * @date 2025-10-20
 */
public interface SmsService {

    /**
     * 发送验证码短信
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 发送结果
     */
    SmsResult sendVerificationCode(String phone, String code);

    /**
     * 发送密码重置验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @return 发送结果
     */
    SmsResult sendPasswordResetCode(String phone, String code);

    /**
     * 发送登录通知
     *
     * @param phone     手机号
     * @param location  登录地点
     * @param ipAddress IP地址
     * @return 发送结果
     */
    SmsResult sendLoginNotification(String phone, String location, String ipAddress);

    /**
     * 发送模板短信
     *
     * @param template 短信模板
     * @return 发送结果
     */
    SmsResult send(SmsTemplate template);

    /**
     * 批量发送短信
     *
     * @param phones   手机号数组
     * @param template 短信模板
     * @return 发送结果数组
     */
    SmsResult[] batchSend(String[] phones, SmsTemplate template);

    /**
     * 查询发送状态
     *
     * @param phone 手机号
     * @param bizId 业务ID
     * @return 状态查询结果
     */
    SmsStatusResult queryStatus(String phone, String bizId);

    /**
     * 验证手机号格式
     *
     * @param phone 手机号
     * @return 是否有效
     */
    boolean validatePhone(String phone);

    /**
     * 获取支持的短信类型
     *
     * @return 短信类型数组
     */
    SmsType[] getSupportedTypes();
}
