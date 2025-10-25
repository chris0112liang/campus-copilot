package com.smartcampus.enrollment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 清退状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Getter
@AllArgsConstructor
public enum ClearanceStatus {

    /**
     * 待清退
     */
    PENDING("待清退"),

    /**
     * 已清退
     */
    CLEARED("已清退"),

    /**
     * 不通过
     */
    REJECTED("不通过");

    private final String description;
}
