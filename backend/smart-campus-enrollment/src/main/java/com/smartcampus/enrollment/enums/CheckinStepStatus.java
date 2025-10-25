package com.smartcampus.enrollment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报到步骤状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum CheckinStepStatus {

    /**
     * 待处理
     */
    PENDING("待处理"),

    /**
     * 进行中
     */
    IN_PROGRESS("进行中"),

    /**
     * 已完成
     */
    COMPLETED("已完成"),

    /**
     * 已跳过
     */
    SKIPPED("已跳过");

    private final String description;
}
