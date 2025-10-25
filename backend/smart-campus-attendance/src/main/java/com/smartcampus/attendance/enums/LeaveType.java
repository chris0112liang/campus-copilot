package com.smartcampus.attendance.enums;

/**
 * 请假类型枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
public enum LeaveType {

    /**
     * 事假
     */
    PERSONAL("事假"),

    /**
     * 病假
     */
    SICK("病假"),

    /**
     * 公假
     */
    OFFICIAL("公假");

    private final String description;

    LeaveType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
