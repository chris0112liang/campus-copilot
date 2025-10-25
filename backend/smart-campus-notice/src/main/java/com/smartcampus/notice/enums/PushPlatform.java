package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 推送平台枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PushPlatform {
    
    /**
     * 极光推送
     */
    JPUSH("jpush", "极光推送"),
    
    /**
     * 个推
     */
    GETUI("getui", "个推");

    /**
     * 平台代码
     */
    private final String code;

    /**
     * 平台名称
     */
    private final String name;

    PushPlatform(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
