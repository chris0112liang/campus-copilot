package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 设备类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum DeviceType {
    
    /**
     * Android设备
     */
    ANDROID("android", "Android"),
    
    /**
     * iOS设备
     */
    IOS("ios", "iOS");

    /**
     * 类型代码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    DeviceType(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
