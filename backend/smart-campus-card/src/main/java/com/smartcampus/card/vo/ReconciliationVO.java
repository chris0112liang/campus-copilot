package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账记录VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class ReconciliationVO implements Serializable {

    /**
     * ID
     */
    private Long id;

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
     * 结算金额
     */
    private BigDecimal settlementAmount;

    /**
     * 对账状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}