package com.smartcampus.finance.enums;

import lombok.Getter;

/**
 * 退费原因枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum RefundReason {
    WITHDRAW_FROM_SCHOOL(1, "退学", "学生退学，全额或按比例退费"),
    SUSPENSION_OF_STUDY(2, "休学", "学生休学，按学期比例退费"),
    TRANSFER_SCHOOL(3, "转学", "学生转学到其他学校"),
    OVERPAYMENT(4, "多缴费用", "学生多缴纳费用，退还多余部分"),
    SCHOLARSHIP_REFUND(5, "奖学金抵扣", "获得奖学金后退费"),
    OTHER(99, "其他原因", "其他特殊情况退费");

    private final Integer code;
    private final String name;
    private final String description;

    RefundReason(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static RefundReason fromCode(Integer code) {
        for (RefundReason reason : values()) {
            if (reason.getCode().equals(code)) {
                return reason;
            }
        }
        throw new IllegalArgumentException("Invalid refund reason code: " + code);
    }
}
