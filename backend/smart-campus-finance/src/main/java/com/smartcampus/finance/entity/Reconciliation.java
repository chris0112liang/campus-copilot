package com.smartcampus.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 对账记录实体类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("finance_reconciliation")
public class Reconciliation implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 对账日期
     */
    private LocalDate reconciliationDate;

    /**
     * 对账类型（1-银行流水，2-第三方支付）
     */
    private Integer reconciliationType;

    /**
     * 系统总金额
     */
    private BigDecimal systemAmount;

    /**
     * 银行/第三方总金额
     */
    private BigDecimal externalAmount;

    /**
     * 差异金额
     */
    private BigDecimal differenceAmount;

    /**
     * 对账状态（0-未对账，1-对账中，2-已平账，3-有差异）
     */
    private Integer status;

    /**
     * 对账笔数
     */
    private Integer recordCount;

    /**
     * 差异笔数
     */
    private Integer differenceCount;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
