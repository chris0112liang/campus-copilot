package com.smartcampus.finance.enums;

import lombok.Getter;

/**
 * 发票类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum InvoiceType {
    ORDINARY(1, "电子普通发票", "个人或单位开具的普通发票"),
    SPECIAL(2, "电子专用发票", "增值税专用发票，可抵扣税款");

    private final Integer code;
    private final String name;
    private final String description;

    InvoiceType(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static InvoiceType fromCode(Integer code) {
        for (InvoiceType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid invoice type code: " + code);
    }
}
