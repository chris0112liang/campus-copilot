package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 社团级别枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团级别（校级/院级）
 */
@Getter
public enum ClubLevel {

    /**
     * 校级社团（全校性质，影响力大）
     */
    UNIVERSITY(1, "校级"),

    /**
     * 院级社团（学院级别，范围较小）
     */
    COLLEGE(2, "院级");

    private final Integer code;
    private final String description;

    ClubLevel(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 级别码
     * @return 枚举值
     */
    public static ClubLevel fromCode(Integer code) {
        for (ClubLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        throw new IllegalArgumentException("无效的社团级别码: " + code);
    }

    /**
     * 验证级别码是否有效
     *
     * @param code 级别码
     * @return 是否有效
     */
    public static boolean isValid(Integer code) {
        try {
            fromCode(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
