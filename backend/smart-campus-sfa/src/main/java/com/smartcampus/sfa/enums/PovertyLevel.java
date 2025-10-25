package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 贫困等级枚举（地区）
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
public enum PovertyLevel {
    /**
     * 国家级贫困县
     */
    NATIONAL("NATIONAL", "国家级贫困县", 15),

    /**
     * 省级贫困县
     */
    PROVINCIAL("PROVINCIAL", "省级贫困县", 10),

    /**
     * 偏远山区
     */
    REMOTE("REMOTE", "偏远山区", 5),

    /**
     * 其他
     */
    NONE("NONE", "其他", 0);

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;
    private final Integer score;

    PovertyLevel(String code, String description, Integer score) {
        this.code = code;
        this.description = description;
        this.score = score;
    }

    /**
     * 根据代码获取贫困等级
     *
     * @param code 代码
     * @return 贫困等级
     */
    public static PovertyLevel fromCode(String code) {
        for (PovertyLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        return NONE;
    }
}
