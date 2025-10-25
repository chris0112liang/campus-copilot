package com.smartcampus.enrollment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 宿舍预分配状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum DormPreallocationStatus {

    /**
     * 已选择
     */
    SELECTED("已选择"),

    /**
     * 已确认
     */
    CONFIRMED("已确认"),

    /**
     * 已取消
     */
    CANCELLED("已取消");

    private final String description;
}
