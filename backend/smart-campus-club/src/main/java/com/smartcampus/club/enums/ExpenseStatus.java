package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 报销状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团报销状态（待审批/已通过/已拒绝/已支付）
 */
@Getter
public enum ExpenseStatus {

    /**
     * 待审批（报销提交后的初始状态）
     */
    PENDING(0, "待审批"),

    /**
     * 已通过（审批通过，待支付）
     */
    APPROVED(1, "已通过"),

    /**
     * 已拒绝（审批不通过）
     */
    REJECTED(2, "已拒绝"),

    /**
     * 已支付（财务已支付）
     */
    PAID(3, "已支付");

    private final Integer code;
    private final String description;

    ExpenseStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static ExpenseStatus fromCode(Integer code) {
        for (ExpenseStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的报销状态码: " + code);
    }

    /**
     * 验证状态码是否有效
     *
     * @param code 状态码
     * @return 是否有效
     */
    public static boolean isValid(Integer code) {
        try {
            fromCode(code);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
