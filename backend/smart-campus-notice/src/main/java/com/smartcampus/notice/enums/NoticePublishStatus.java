package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 通知发布状态枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Getter
public enum NoticePublishStatus {

    /**
     * 草稿
     */
    DRAFT("草稿"),

    /**
     * 已发布
     */
    PUBLISHED("已发布"),

    /**
     * 定时发布
     */
    SCHEDULED("定时发布");

    private final String description;

    NoticePublishStatus(String description) {
        this.description = description;
    }
}
