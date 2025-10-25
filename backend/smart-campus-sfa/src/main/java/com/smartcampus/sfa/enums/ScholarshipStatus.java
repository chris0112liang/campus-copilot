package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 奖学金状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum ScholarshipStatus {
    /**
     * 启用
     */
    ENABLED(1, "启用"),

    /**
     * 禁用
     */
    DISABLED(0, "禁用");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String name;

    ScholarshipStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
