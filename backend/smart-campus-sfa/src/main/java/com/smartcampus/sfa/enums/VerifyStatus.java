package com.smartcampus.sfa.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 审核状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
public enum VerifyStatus {
    /**
     * 待审核
     */
    PENDING("PENDING", "待审核"),

    /**
     * 审核通过
     */
    APPROVED("APPROVED", "审核通过"),

    /**
     * 审核驳回
     */
    REJECTED("REJECTED", "审核驳回");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    VerifyStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据代码获取审核状态
     *
     * @param code 代码
     * @return 审核状态
     */
    public static VerifyStatus fromCode(String code) {
        for (VerifyStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return PENDING;
    }
}
