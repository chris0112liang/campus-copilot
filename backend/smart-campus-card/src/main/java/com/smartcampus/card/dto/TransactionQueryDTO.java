package com.smartcampus.card.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易记录查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)

public class TransactionQueryDTO extends PageQuery {

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 交易单号
     */
    private String transactionNo;

    /**
     * 交易类型
     */
    private String transactionType;

    /**
     * 商户ID
     */
    private Long merchantId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 最小金额
     */
    private BigDecimal minAmount;

    /**
     * 最大金额
     */
    private BigDecimal maxAmount;

    /**
     * 开始时间
     */
    private LocalDateTime startDate;

    /**
     * 结束时间
     */
    private LocalDateTime endDate;

    /**
     * 状态
     */
    private String status;
}