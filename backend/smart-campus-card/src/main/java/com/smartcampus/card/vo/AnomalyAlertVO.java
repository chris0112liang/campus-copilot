package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 异常告警VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 一卡通异常告警视图对象
 */
@Data
@Schema(description = "异常告警视图对象")

public class AnomalyAlertVO {

    @Schema(description = "告警ID")
    private Long id;

    @Schema(description = "卡片ID")
    private Long cardId;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "异常类型：FREQUENT_TRANSACTION-频繁交易，LARGE_AMOUNT-大额消费，REMOTE_CONSUME-异地消费，MIDNIGHT_CONSUME-深夜消费，BALANCE_ABNORMAL-余额异常")
    private String anomalyType;

    @Schema(description = "异常等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重")
    private String anomalyLevel;

    @Schema(description = "异常描述")
    private String description;

    @Schema(description = "相关交易ID")
    private Long transactionId;

    @Schema(description = "相关交易号")
    private String transactionNo;

    @Schema(description = "涉及金额")
    private BigDecimal amount;

    @Schema(description = "发生时间")
    private LocalDateTime occurTime;

    @Schema(description = "发现时间")
    private LocalDateTime detectTime;

    @Schema(description = "处理状态：PENDING-待处理，PROCESSING-处理中，RESOLVED-已解决，IGNORED-已忽略")
    private String handleStatus = "PENDING";

    @Schema(description = "处理人ID")
    private Long handleUserId;

    @Schema(description = "处理人姓名")
    private String handleUserName;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "处理结果")
    private String handleResult;

    @Schema(description = "处理备注")
    private String handleRemark;

    @Schema(description = "是否自动处理")
    private Boolean autoHandled = false;

    @Schema(description = "规则ID")
    private Long ruleId;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}