package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 学位类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum DegreeType {

    /**
     * 学士
     */
    BACHELOR(1, "学士"),

    /**
     * 硕士
     */
    MASTER(2, "硕士"),

    /**
     * 博士
     */
    DOCTOR(3, "博士");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    DegreeType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
