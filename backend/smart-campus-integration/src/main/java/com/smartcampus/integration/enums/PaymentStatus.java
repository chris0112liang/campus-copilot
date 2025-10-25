package com.smartcampus.integration.enums;

import lombok.Getter;

/**
 * 支付状态枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PaymentStatus {
    PENDING(0, "待支付", "订单已创建，等待用户支付"),
    PROCESSING(1, "支付中", "用户已提交支付，等待第三方确认"),
    SUCCESS(2, "支付成功", "支付完成"),
    FAILED(3, "支付失败", "支付失败"),
    CLOSED(4, "已关闭", "订单已关闭（超时或手动关闭）"),
    REFUNDING(5, "退款中", "退款申请已提交"),
    REFUNDED(6, "已退款", "退款成功");

    private final Integer code;
    private final String name;
    private final String description;

    PaymentStatus(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static PaymentStatus fromCode(Integer code) {
        for (PaymentStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid payment status code: " + code);
    }

    public boolean isSuccess() {
        return this == SUCCESS;
    }

    public boolean isFinal() {
        return this == SUCCESS || this == FAILED || this == CLOSED || this == REFUNDED;
    }
}
