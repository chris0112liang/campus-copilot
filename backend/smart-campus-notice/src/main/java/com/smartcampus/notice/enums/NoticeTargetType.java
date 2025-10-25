package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 通知推送目标类型枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Getter
public enum NoticeTargetType {

    /**
     * 全体用户
     */
    ALL("全体用户"),

    /**
     * 按角色
     */
    ROLE("按角色"),

    /**
     * 按专业
     */
    MAJOR("按专业"),

    /**
     * 按年级
     */
    GRADE("按年级"),

    /**
     * 按班级
     */
    CLASS("按班级"),

    /**
     * 手动指定用户
     */
    CUSTOM("手动指定用户");

    private final String description;

    NoticeTargetType(String description) {
        this.description = description;
    }
}
