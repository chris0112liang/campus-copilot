package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 交易退款DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class TransactionRefundDTO implements Serializable {

    /**
     * 原交易单号
     */
    @NotBlank(message = "交易单号不能为空")
    private String transactionNo;

    /**
     * 退款金额
     */
    @NotNull(message = "退款金额不能为空")
    private BigDecimal refundAmount;

    /**
     * 退款原因
     */
    @NotBlank(message = "退款原因不能为空")
    private String reason;
}