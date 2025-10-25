package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账记录实体类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 商户对账、结算记录，用于财务管理和资金清算
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_reconciliation")

public class CardReconciliation extends BaseEntity {

    /**
     * 对账日期
     */
    private LocalDate reconciliationDate;

    /**
     * 商户ID
     */
    private Long merchantId;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 交易总笔数
     */
    private Integer totalCount;

    /**
     * 交易总金额
     */
    private BigDecimal totalAmount;

    /**
     * 成功笔数
     */
    private Integer successCount;

    /**
     * 成功金额
     */
    private BigDecimal successAmount;

    /**
     * 失败笔数
     */
    private Integer failedCount;

    /**
     * 失败金额
     */
    private BigDecimal failedAmount;

    /**
     * 手续费金额
     */
    private BigDecimal commissionAmount;

    /**
     * 结算金额（总金额-手续费）
     */
    private BigDecimal settlementAmount;

    /**
     * 对账状态（PENDING-待对账，COMPLETED-已完成，EXCEPTION-异常）
     */
    private String status;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 对账时间
     */
    private LocalDateTime reconciliationTime;

    /**
     * 备注
     */
    private String remark;
}