package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 异常告警实体类
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 存储一卡通异常交易告警信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_anomaly_alert")

public class AnomalyAlert extends BaseEntity {

    /**
     * 卡片ID
     */
    @TableField("card_id")
    private Long cardId;

    /**
     * 卡号
     */
    @TableField("card_number")
    private String cardNumber;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户姓名
     */
    @TableField("user_name")
    private String userName;

    /**
     * 异常类型：FREQUENT_TRANSACTION-频繁交易，LARGE_AMOUNT-大额消费，
     * REMOTE_CONSUME-异地消费，MIDNIGHT_CONSUME-深夜消费，
     * DUPLICATE_TRANSACTION-重复交易，BALANCE_ABNORMAL-余额异常
     */
    @TableField("anomaly_type")
    private String anomalyType;

    /**
     * 异常等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重
     */
    @TableField("anomaly_level")
    private String anomalyLevel;

    /**
     * 异常描述
     */
    @TableField("description")
    private String description;

    /**
     * 相关交易ID
     */
    @TableField("transaction_id")
    private Long transactionId;

    /**
     * 相关交易号
     */
    @TableField("transaction_no")
    private String transactionNo;

    /**
     * 涉及金额
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 发生时间
     */
    @TableField("occur_time")
    private LocalDateTime occurTime;

    /**
     * 发现时间
     */
    @TableField("detect_time")
    private LocalDateTime detectTime;

    /**
     * 处理状态：PENDING-待处理，PROCESSING-处理中，
     * RESOLVED-已解决，IGNORED-已忽略
     */
    @TableField("handle_status")
    private String handleStatus;

    /**
     * 处理人ID
     */
    @TableField("handle_user_id")
    private Long handleUserId;

    /**
     * 处理人姓名
     */
    @TableField("handle_user_name")
    private String handleUserName;

    /**
     * 处理时间
     */
    @TableField("handle_time")
    private LocalDateTime handleTime;

    /**
     * 处理结果
     */
    @TableField("handle_result")
    private String handleResult;

    /**
     * 处理备注
     */
    @TableField("handle_remark")
    private String handleRemark;

    /**
     * 是否自动处理
     */
    @TableField("auto_handled")
    private Boolean autoHandled;

    /**
     * 规则ID
     */
    @TableField("rule_id")
    private Long ruleId;

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;
}
