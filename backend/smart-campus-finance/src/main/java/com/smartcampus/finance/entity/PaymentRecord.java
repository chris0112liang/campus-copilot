package com.smartcampus.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentNo;
    private Long feeId;
    private String billNo;
    private BigDecimal paymentAmount;
    private Integer paymentMethod;
    private Integer paymentStatus;
    private String transactionNo;
    private String channelTransactionNo;
    private LocalDateTime initiateTime;
    private LocalDateTime completeTime;
    private String receiptNo;
    private String receiptUrl;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private String status;
}
