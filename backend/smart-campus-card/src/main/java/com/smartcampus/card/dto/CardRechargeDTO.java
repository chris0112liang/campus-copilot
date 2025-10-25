package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * 一卡通充值DTO
 * 
 * @author Smart Campus Team
 * @date 2025-10-12
 */
@Data

public class CardRechargeDTO {
    
    /**
     * 一卡通卡号
     */
    @NotNull(message = "卡号不能为空")
    private String cardNumber;
    
    /**
     * 充值金额
     */
    @NotNull(message = "充值金额不能为空")
    @Positive(message = "充值金额必须大于0")
    private BigDecimal amount;
    
    /**
     * 充值方式
     */
    private String rechargeType;
    
    /**
     * 备注
     */
    private String remark;
}