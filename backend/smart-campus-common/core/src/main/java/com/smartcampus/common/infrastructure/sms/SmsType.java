package com.smartcampus.common.infrastructure.sms;

/**
 * 短信类型枚举
 *
 * @author BaSui
 * @date 2025-10-20
 */
public enum SmsType {
    /**
     * 验证码短信
     */
    VERIFICATION_CODE,

    /**
     * 密码重置短信
     */
    PASSWORD_RESET,

    /**
     * 登录通知短信
     */
    LOGIN_NOTIFICATION,

    /**
     * 系统通知短信
     */
    SYSTEM_NOTIFICATION
}
