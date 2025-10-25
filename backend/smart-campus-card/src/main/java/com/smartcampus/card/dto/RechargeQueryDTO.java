package com.smartcampus.card.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值记录查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)

public class RechargeQueryDTO extends PageQuery {

    /**
     * 卡片ID
     */
    private Long cardId;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 充值单号
     */
    private String rechargeNo;

    /**
     * 充值方式
     */
    private String rechargeMethod;

    /**
     * 充值渠道
     */
    private String channel;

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

    /**
     * 操作员ID
     */
    private Long operatorId;
}