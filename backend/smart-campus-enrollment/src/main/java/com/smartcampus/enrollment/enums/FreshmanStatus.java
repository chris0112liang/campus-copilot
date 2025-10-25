package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 新生状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum FreshmanStatus {

    /**
     * 待审核
     */
    PENDING(0, "待审核"),

    /**
     * 已审核
     */
    APPROVED(1, "已审核"),

    /**
     * 已报到
     */
    REGISTERED(2, "已报到");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    FreshmanStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
