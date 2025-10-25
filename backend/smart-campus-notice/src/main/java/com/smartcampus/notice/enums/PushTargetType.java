package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 推送目标类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PushTargetType {
    
    /**
     * 单推
     */
    SINGLE("single", "单推"),
    
    /**
     * 批量推送
     */
    BATCH("batch", "批量推送"),
    
    /**
     * 全员推送
     */
    ALL("all", "全员推送");

    /**
     * 类型代码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    PushTargetType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
