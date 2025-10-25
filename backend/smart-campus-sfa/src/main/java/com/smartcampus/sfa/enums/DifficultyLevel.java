package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 困难等级枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
public enum DifficultyLevel {
    /**
     * 特殊困难（0-30分）
     */
    SPECIAL(1, "特殊困难", 0, 30),

    /**
     * 困难（31-60分）
     */
    DIFFICULT(2, "困难", 31, 60),

    /**
     * 一般困难（61-80分）
     */
    GENERAL(3, "一般困难", 61, 80),

    /**
     * 不困难（81-100分）
     */
    NONE(4, "不困难", 81, 100);

    @EnumValue
    @JsonValue
    private final Integer code;
    private final String description;
    private final Integer minScore;
    private final Integer maxScore;

    DifficultyLevel(Integer code, String description, Integer minScore, Integer maxScore) {
        this.code = code;
        this.description = description;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    /**
     * 根据评分获取困难等级
     *
     * @param score 评分（0-100）
     * @return 困难等级
     */
    public static DifficultyLevel fromScore(Integer score) {
        if (score == null) {
            return NONE;
        }
        for (DifficultyLevel level : values()) {
            if (score >= level.getMinScore() && score <= level.getMaxScore()) {
                return level;
            }
        }
        return NONE;
    }

    /**
     * 根据代码获取困难等级
     *
     * @param code 代码
     * @return 困难等级
     */
    public static DifficultyLevel fromCode(Integer code) {
        for (DifficultyLevel level : values()) {
            if (level.getCode().equals(code)) {
                return level;
            }
        }
        return NONE;
    }
}
