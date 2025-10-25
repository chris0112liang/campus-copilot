package com.smartcampus.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentRecordVO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentNo;
    private Long feeId;
    private String billNo;
    private BigDecimal paymentAmount;
    private Integer paymentMethod;
    private String paymentMethodName;
    private Integer paymentStatus;
    private String paymentStatusName;
    private String transactionNo;
    private String channelTransactionNo;
    private LocalDateTime initiateTime;
    private LocalDateTime completeTime;
    private String receiptNo;
    private String receiptUrl;
    private Long operatorId;
    private String operatorName;
    private String remark;
}
