package com.smartcampus.finance.enums;

import lombok.Getter;

/**
 * 退费状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum RefundStatus {
    PENDING(0, "待审批", "退费申请已提交，等待审批"),
    APPROVED(1, "审批通过", "退费申请已通过，等待执行"),
    REJECTED(2, "审批拒绝", "退费申请被拒绝"),
    REFUNDED(3, "已退费", "退费已完成"),
    CANCELLED(4, "已取消", "退费申请已取消");

    private final Integer code;
    private final String name;
    private final String description;

    RefundStatus(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static RefundStatus fromCode(Integer code) {
        for (RefundStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid refund status code: " + code);
    }
}
