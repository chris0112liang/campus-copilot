package com.smartcampus.card.enums;

import lombok.Getter;

/**
 * 交易类型枚举
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义一卡通交易类型
 */
@Getter
public enum TransactionType {

    RECHARGE("RECHARGE", "充值"),
    CONSUME("CONSUME", "消费"),
    REFUND("REFUND", "退款"),
    TRANSFER("TRANSFER", "转账"),
    WITHDRAW("WITHDRAW", "提现"),
    DEPOSIT_PAY("DEPOSIT_PAY", "缴纳押金"),
    DEPOSIT_REFUND("DEPOSIT_REFUND", "退还押金");

    private final String code;
    private final String description;

    TransactionType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static TransactionType getByCode(String code) {
        for (TransactionType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}