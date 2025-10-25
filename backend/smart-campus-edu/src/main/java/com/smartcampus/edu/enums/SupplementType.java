package com.smartcampus.edu.enums;

import lombok.Getter;

/**
 * 补退选类型枚举
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理 - 补选/退选类型
 */
@Getter
public enum SupplementType {
    /**
     * 补选
     */
    SUPPLEMENT("补选"),

    /**
     * 退选
     */
    WITHDRAWAL("退选");

    private final String description;

    SupplementType(String description) {
        this.description = description;
    }
}
