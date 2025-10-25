package com.smartcampus.monitoring.enums;

import lombok.Getter;

/**
 * 告警级别枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
public enum AlertLevel {

    /**
     * 信息级别（蓝色）
     */
    INFO("info", "信息", "💡"),

    /**
     * 警告级别（黄色）
     */
    WARNING("warning", "警告", "⚠️"),

    /**
     * 错误级别（橙色）
     */
    ERROR("error", "错误", "❌"),

    /**
     * 严重级别（红色）
     */
    CRITICAL("critical", "严重", "🚨");

    /**
     * 级别代码
     */
    private final String code;

    /**
     * 级别名称
     */
    private final String name;

    /**
     * 级别图标
     */
    private final String icon;

    AlertLevel(String code, String name, String icon) {
        this.code = code;
        this.name = name;
        this.icon = icon;
    }

    /**
     * 是否需要@所有人
     */
    public boolean shouldAtAll() {
        return this == CRITICAL;
    }
}
