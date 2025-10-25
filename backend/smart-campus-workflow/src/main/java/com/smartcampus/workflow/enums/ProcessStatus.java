package com.smartcampus.workflow.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
@AllArgsConstructor
public enum ProcessStatus {

    /**
     * 运行中
     */
    RUNNING("running", "运行中"),

    /**
     * 已完成
     */
    COMPLETED("completed", "已完成"),

    /**
     * 已挂起
     */
    SUSPENDED("suspended", "已挂起"),

    /**
     * 已终止
     */
    TERMINATED("terminated", "已终止"),

    /**
     * 已取消
     */
    CANCELLED("cancelled", "已取消");

    private final String code;
    private final String description;

    public static ProcessStatus fromCode(String code) {
        for (ProcessStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown process status: " + code);
    }
}
