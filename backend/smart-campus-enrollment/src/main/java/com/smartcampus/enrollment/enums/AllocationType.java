package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 宿舍分配方式枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum AllocationType {

    /**
     * 自选
     */
    SELF_SELECT(1, "自选"),

    /**
     * 系统分配
     */
    SYSTEM_ASSIGN(2, "系统分配"),

    /**
     * 手动分配
     */
    MANUAL_ASSIGN(3, "手动分配");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    AllocationType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
