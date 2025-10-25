package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 申请状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum ApplicationStatus {
    /**
     * 待提交
     */
    DRAFT(0, "待提交"),

    /**
     * 待审核
     */
    PENDING(1, "待审核"),

    /**
     * 初审通过
     */
    FIRST_APPROVED(2, "初审通过"),

    /**
     * 初审驳回
     */
    FIRST_REJECTED(3, "初审驳回"),

    /**
     * 复审通过
     */
    SECOND_APPROVED(4, "复审通过"),

    /**
     * 复审驳回
     */
    SECOND_REJECTED(5, "复审驳回"),

    /**
     * 公示中
     */
    PUBLICIZING(6, "公示中"),

    /**
     * 已批准
     */
    APPROVED(7, "已批准"),

    /**
     * 已驳回
     */
    REJECTED(8, "已驳回"),

    /**
     * 已发放
     */
    PAID(9, "已发放"),

    /**
     * 已取消
     */
    CANCELLED(10, "已取消");

    @EnumValue
    private final Integer code;

    @JsonValue
    private final String name;

    ApplicationStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
