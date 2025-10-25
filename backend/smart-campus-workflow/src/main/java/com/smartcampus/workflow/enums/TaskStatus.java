package com.smartcampus.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
@AllArgsConstructor
public enum TaskStatus {

    /**
     * 待处理
     */
    PENDING("pending", "待处理"),

    /**
     * 处理中
     */
    IN_PROGRESS("in_progress", "处理中"),

    /**
     * 已完成
     */
    COMPLETED("completed", "已完成"),

    /**
     * 已驳回
     */
    REJECTED("rejected", "已驳回"),

    /**
     * 已取消
     */
    CANCELLED("cancelled", "已取消"),

    /**
     * 已超时
     */
    TIMEOUT("timeout", "已超时");

    private final String code;
    private final String description;

    public static TaskStatus fromCode(String code) {
        for (TaskStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status: " + code);
    }
}
