package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易明细VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通交易明细视图对象
 */
@Data
@Schema(description = "交易明细视图对象")

public class TransactionDetailVO {

    @Schema(description = "交易ID")
    private Long id;

    @Schema(description = "交易流水号")
    private String transactionNo;

    @Schema(description = "卡片ID")
    private Long cardId;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户类型：STUDENT-学生，TEACHER-教师，STAFF-职工")
    private String userType;

    @Schema(description = "交易类型：CONSUME-消费，RECHARGE-充值，REFUND-退款，TRANSFER-转账")
    private String transactionType;

    @Schema(description = "交易类型名称")
    private String transactionTypeName;

    @Schema(description = "交易金额")
    private BigDecimal amount;

    @Schema(description = "交易前余额")
    private BigDecimal balanceBefore;

    @Schema(description = "交易后余额")
    private BigDecimal balanceAfter;

    @Schema(description = "商户类型：CANTEEN-食堂，STORE-超市，PRINT-打印，LAUNDRY-洗衣，ONLINE-在线充值，CASH-现金充值")
    private String merchantType;

    @Schema(description = "商户类型名称")
    private String merchantTypeName;

    @Schema(description = "商户ID")
    private Long merchantId;

    @Schema(description = "商户编码")
    private String merchantCode;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "设备编号")
    private String deviceNo;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "操作员ID")
    private Long operatorId;

    @Schema(description = "操作员姓名")
    private String operatorName;

    @Schema(description = "交易时间")
    private LocalDateTime transactionTime;

    @Schema(description = "交易状态：SUCCESS-成功，FAILED-失败，PENDING-处理中，REVERSED-已撤销")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "支付方式：CARD-刷卡，ALIPAY-支付宝，WECHAT-微信，CASH-现金，BANK-银行转账")
    private String paymentMethod;

    @Schema(description = "支付方式名称")
    private String paymentMethodName;

    @Schema(description = "第三方支付单号")
    private String thirdPartyOrderNo;

    @Schema(description = "原始交易号（退款时关联）")
    private String originalTransactionNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}