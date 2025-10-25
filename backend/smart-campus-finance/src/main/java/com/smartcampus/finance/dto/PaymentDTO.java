package com.smartcampus.finance.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentDTO {
    private Long feeId;
    private BigDecimal paymentAmount;
    private Integer paymentMethod;
    private String channelTransactionNo;
    private Long operatorId;
    private String operatorName;
    private String remark;
}
