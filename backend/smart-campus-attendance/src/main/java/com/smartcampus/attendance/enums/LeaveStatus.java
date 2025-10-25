package com.smartcampus.attendance.enums;

/**
 * 请假审批状态枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
public enum LeaveStatus {

    /**
     * 待审批
     */
    PENDING("待审批"),

    /**
     * 已通过
     */
    APPROVED("已通过"),

    /**
     * 已拒绝
     */
    REJECTED("已拒绝"),

    /**
     * 已取消
     */
    CANCELLED("已取消");

    private final String description;

    LeaveStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
