package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 活动类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动类型（讲座/竞赛/文艺/体育/志愿服务），用于第二课堂学分分类
 */
@Getter
public enum ActivityType {

    /**
     * 讲座类活动（学术讲座、经验分享等）
     */
    LECTURE(1, "讲座", 1),

    /**
     * 竞赛类活动（学科竞赛、技能比赛等）
     */
    COMPETITION(2, "竞赛", 3),

    /**
     * 文艺类活动（文艺演出、文化活动等）
     */
    CULTURAL(3, "文艺", 2),

    /**
     * 体育类活动（体育比赛、运动会等）
     */
    SPORTS(4, "体育", 2),

    /**
     * 志愿服务类活动（公益活动、志愿服务等）
     */
    VOLUNTEER(5, "志愿服务", 2);

    private final Integer code;
    private final String description;
    private final Integer defaultCredit; // 默认学分

    ActivityType(Integer code, String description, Integer defaultCredit) {
        this.code = code;
        this.description = description;
        this.defaultCredit = defaultCredit;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 类型码
     * @return 枚举值
     */
    public static ActivityType fromCode(Integer code) {
        for (ActivityType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("无效的活动类型码: " + code);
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
