package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 邮件发送状态枚举
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 邮件历史记录的发送状态枚举值
 */
@Getter
public enum MailStatus {

    /**
     * 待发送（邮件已创建但尚未发送）
     */
    PENDING("待发送"),

    /**
     * 发送中（正在发送邮件）
     */
    SENDING("发送中"),

    /**
     * 已发送（邮件成功发送）
     */
    SENT("已发送"),

    /**
     * 发送失败（邮件发送失败）
     */
    FAILED("发送失败");

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 构造函数
     */
    MailStatus(String description) {
        this.description = description;
    }
}
