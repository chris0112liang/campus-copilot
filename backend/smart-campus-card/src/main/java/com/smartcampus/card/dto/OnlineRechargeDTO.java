package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 在线充值DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class OnlineRechargeDTO implements Serializable {

    /**
     * 卡号
     */
    @NotBlank(message = "卡号不能为空")
    private String cardNumber;

    /**
     * 充值金额
     */
    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "1.00", message = "充值金额最小1元")
    private BigDecimal amount;

    /**
     * 支付方式（ALIPAY/WECHAT）
     */
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    /**
     * 备注
     */
    private String remark;
}