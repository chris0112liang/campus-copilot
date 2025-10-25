package com.smartcampus.club.enums;

import lombok.Getter;

/**
 * 报名状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名状态（待审核/已通过/已拒绝/已取消）
 */
@Getter
public enum EnrollmentStatus {

    /**
     * 待审核（报名提交后的初始状态）
     */
    PENDING(0, "待审核"),

    /**
     * 已通过（审核通过，可以参加活动）
     */
    APPROVED(1, "已通过"),

    /**
     * 已拒绝（审核不通过）
     */
    REJECTED(2, "已拒绝"),

    /**
     * 已取消（学生主动取消报名）
     */
    CANCELLED(3, "已取消");

    private final Integer code;
    private final String description;

    EnrollmentStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 状态码
     * @return 枚举值
     */
    public static EnrollmentStatus fromCode(Integer code) {
        for (EnrollmentStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的报名状态码: " + code);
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
