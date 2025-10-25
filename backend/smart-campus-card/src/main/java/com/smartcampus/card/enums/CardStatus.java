package com.smartcampus.card.enums;

import lombok.Getter;

/**
 * 卡片状态枚举
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义一卡通的各种状态
 */
@Getter
public enum CardStatus {

    NORMAL("NORMAL", "正常"),
    LOST("LOST", "挂失"),
    FROZEN("FROZEN", "冻结"),
    CANCELLED("CANCELLED", "注销");

    private final String code;
    private final String description;

    CardStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CardStatus getByCode(String code) {
        for (CardStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}