package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 充值统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class RechargeStatisticsVO implements Serializable {

    /**
     * 统计日期
     */
    private LocalDate date;

    /**
     * 充值总笔数
     */
    private Integer count;

    /**
     * 充值总金额
     */
    private BigDecimal totalAmount;

    /**
     * 赠送总金额
     */
    private BigDecimal totalBonus;

    /**
     * 实际到账总金额
     */
    private BigDecimal totalActualAmount;

    /**
     * 现金充值笔数
     */
    private Integer cashCount;

    /**
     * 现金充值金额
     */
    private BigDecimal cashAmount;

    /**
     * 在线充值笔数
     */
    private Integer onlineCount;

    /**
     * 在线充值金额
     */
    private BigDecimal onlineAmount;

    /**
     * 支付宝充值金额
     */
    private BigDecimal alipayAmount;

    /**
     * 微信充值金额
     */
    private BigDecimal wechatAmount;

    /**
     * 平均充值金额
     */
    private BigDecimal avgAmount;

    /**
     * 最大充值金额
     */
    private BigDecimal maxAmount;

    /**
     * 最小充值金额
     */
    private BigDecimal minAmount;

    /**
     * 充值用户数
     */
    private Integer userCount;

    /**
     * 退款笔数
     */
    private Integer refundCount;

    /**
     * 退款金额
     */
    private BigDecimal refundAmount;
}