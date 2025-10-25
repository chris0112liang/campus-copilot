package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 结算DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class SettlementDTO implements Serializable {

    /**
     * 商户ID
     */
    @NotNull(message = "商户ID不能为空")
    private Long merchantId;

    /**
     * 结算日期
     */
    @NotNull(message = "结算日期不能为空")
    private LocalDate settlementDate;

    /**
     * 结算周期（DAILY/WEEKLY/MONTHLY）
     */
    private String settlementCycle;

    /**
     * 备注
     */
    private String remark;
}