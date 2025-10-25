package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 消息阅读状态枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Getter
public enum MessageReadStatus {

    /**
     * 未读
     */
    UNREAD("未读"),

    /**
     * 已读
     */
    READ("已读");

    private final String description;

    MessageReadStatus(String description) {
        this.description = description;
    }
}
