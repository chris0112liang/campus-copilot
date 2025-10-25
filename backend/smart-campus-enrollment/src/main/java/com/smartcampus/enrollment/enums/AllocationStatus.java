package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 宿舍预分配状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum AllocationStatus {

    /**
     * 待确认
     */
    PENDING(0, "待确认"),

    /**
     * 已确认
     */
    CONFIRMED(1, "已确认"),

    /**
     * 已取消
     */
    CANCELLED(2, "已取消");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    AllocationStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
