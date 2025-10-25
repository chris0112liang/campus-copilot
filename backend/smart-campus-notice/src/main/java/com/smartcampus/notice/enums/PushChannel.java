package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 推送渠道枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PushChannel {
    
    /**
     * 邮件
     */
    EMAIL("email", "邮件"),
    
    /**
     * 短信
     */
    SMS("sms", "短信"),
    
    /**
     * APP推送
     */
    APP_PUSH("app_push", "APP推送"),
    
    /**
     * 微信模板消息
     */
    WECHAT("wechat", "微信"),
    
    /**
     * 站内信
     */
    SITE_MESSAGE("site", "站内信");

    /**
     * 渠道代码
     */
    private final String code;

    /**
     * 渠道名称
     */
    private final String name;

    PushChannel(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
