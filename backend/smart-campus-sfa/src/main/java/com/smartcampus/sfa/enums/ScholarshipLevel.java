package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 奖学金等级枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum ScholarshipLevel {
    /**
     * 国家奖学金（8000元）
     */
    NATIONAL(1, "国家奖学金", 8000),

    /**
     * 国家励志奖学金（5000元）
     */
    NATIONAL_励志(2, "国家励志奖学金", 5000),

    /**
     * 省级奖学金（3000元）
     */
    PROVINCIAL(3, "省级奖学金", 3000),

    /**
     * 校级一等奖学金（2000元）
     */
    SCHOOL_FIRST(4, "校级一等奖学金", 2000),

    /**
     * 校级二等奖学金（1500元）
     */
    SCHOOL_SECOND(5, "校级二等奖学金", 1500),

    /**
     * 校级三等奖学金（1000元）
     */
    SCHOOL_THIRD(6, "校级三等奖学金", 1000),

    /**
     * 单项奖学金（500元）
     */
    SPECIAL(7, "单项奖学金", 500);

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String name;

    private final Integer defaultAmount;

    ScholarshipLevel(Integer code, String name, Integer defaultAmount) {
        this.code = code;
        this.name = name;
        this.defaultAmount = defaultAmount;
    }
}
