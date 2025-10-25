package com.smartcampus.finance.enums;

import lombok.Getter;

/**
 * 发票状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum InvoiceStatus {
    PENDING(0, "未开具", "发票申请已提交，等待开具"),
    ISSUED(1, "已开具", "发票已成功开具"),
    VOIDED(2, "已作废", "发票已作废");

    private final Integer code;
    private final String name;
    private final String description;

    InvoiceStatus(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static InvoiceStatus fromCode(Integer code) {
        for (InvoiceStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid invoice status code: " + code);
    }
}
