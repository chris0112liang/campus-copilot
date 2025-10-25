package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 一卡通VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class CardVO implements Serializable {

    /**
     * ID
     */
    private Long id;

    /**
     * 卡号
     */
    private String cardNumber;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 持卡人姓名
     */
    private String holderName;

    /**
     * 持卡人类型
     */
    private String holderType;

    /**
     * 持卡人类型名称
     */
    private String holderTypeName;

    /**
     * 学号/工号
     */
    private String holderCode;

    /**
     * 手机号（脱敏）
     */
    private String phone;

    /**
     * 卡片状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 余额
     */
    private BigDecimal balance;

    /**
     * 押金
     */
    private BigDecimal deposit;

    /**
     * 日消费限额
     */
    private BigDecimal dailyLimit;

    /**
     * 单次消费限额
     */
    private BigDecimal singleLimit;

    /**
     * 发卡日期
     */
    private LocalDateTime issueDate;

    /**
     * 有效期开始
     */
    private LocalDateTime validFrom;

    /**
     * 有效期结束
     */
    private LocalDateTime validUntil;

    /**
     * 最后使用时间
     */
    private LocalDateTime lastUsedTime;

    /**
     * 今日消费额
     */
    private BigDecimal todayConsumption;

    /**
     * 本月消费额
     */
    private BigDecimal monthlyConsumption;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}