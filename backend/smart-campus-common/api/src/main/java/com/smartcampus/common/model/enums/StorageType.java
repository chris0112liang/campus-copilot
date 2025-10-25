package com.smartcampus.common.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 存储类型枚举
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 定义文件存储方式
 */
@Getter
@AllArgsConstructor
public enum StorageType {

    /**
     * 本地存储
     */
    LOCAL("LOCAL", "本地存储"),

    /**
     * 对象存储（OSS）
     */
    OSS("OSS", "对象存储");

    /**
     * 存储类型代码
     */
    private final String code;

    /**
     * 存储类型描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     */
    public static StorageType fromCode(String code) {
        for (StorageType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return LOCAL;
    }
}
