package com.smartcampus.enrollment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 绿色通道申请状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum GreenChannelStatus {

    /**
     * 待审批
     */
    PENDING(0, "待审批"),

    /**
     * 已通过
     */
    APPROVED(1, "已通过"),

    /**
     * 已拒绝
     */
    REJECTED(2, "已拒绝"),

    /**
     * 已缴清
     */
    PAID(3, "已缴清");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    GreenChannelStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
