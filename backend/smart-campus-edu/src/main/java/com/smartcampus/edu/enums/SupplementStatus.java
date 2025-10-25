package com.smartcampus.edu.enums;

import lombok.Getter;

/**
 * 补退选状态枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理 - 审批状态
 */
@Getter
public enum SupplementStatus {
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

    SupplementStatus(String description) {
        this.description = description;
    }
}
