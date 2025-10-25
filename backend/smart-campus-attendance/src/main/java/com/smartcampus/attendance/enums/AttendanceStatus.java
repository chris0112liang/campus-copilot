package com.smartcampus.attendance.enums;

/**
 * 考勤状态枚举
 *
 * @author BaSui
 * @date 2025-10-09
 */
public enum AttendanceStatus {

    /**
     * 正常出勤
     */
    PRESENT("正常"),

    /**
     * 迟到
     */
    LATE("迟到"),

    /**
     * 早退
     */
    EARLY_LEAVE("早退"),

    /**
     * 旷课
     */
    ABSENT("旷课"),

    /**
     * 请假
     */
    LEAVE("请假");

    private final String description;

    AttendanceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
