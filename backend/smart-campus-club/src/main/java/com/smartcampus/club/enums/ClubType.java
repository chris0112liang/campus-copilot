package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 社团类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团类型（学术/文艺/体育/公益/创新创业）
 */
@Getter
public enum ClubType {

    /**
     * 学术类社团（计算机协会、数学建模等）
     */
    ACADEMIC(1, "学术"),

    /**
     * 文艺类社团（舞蹈社、音乐社等）
     */
    CULTURAL(2, "文艺"),

    /**
     * 体育类社团（篮球社、羽毛球社等）
     */
    SPORTS(3, "体育"),

    /**
     * 公益类社团（志愿者协会、环保协会等）
     */
    PUBLIC_WELFARE(4, "公益"),

    /**
     * 创新创业类社团（创业俱乐部、科技创新社等）
     */
    INNOVATION(5, "创新创业");

    private final Integer code;
    private final String description;

    ClubType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 类型码
     * @return 枚举值
     */
    public static ClubType fromCode(Integer code) {
        for (ClubType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的社团类型码: " + code);
    }

    /**
     * 验证类型码是否有效
     *
     * @param code 类型码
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
