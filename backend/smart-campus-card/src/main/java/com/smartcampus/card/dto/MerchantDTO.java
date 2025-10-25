package com.smartcampus.card.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商户DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class MerchantDTO implements Serializable {

    /**
     * 商户名称
     */
    @NotBlank(message = "商户名称不能为空")
    private String merchantName;

    /**
     * 商户类型（CANTEEN/SUPERMARKET/PRINT/LIBRARY/OTHER）
     */
    @NotBlank(message = "商户类型不能为空")
    private String merchantType;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 商户地址
     */
    private String address;

    /**
     * 所在楼栋
     */
    private String building;

    /**
     * 楼层
     */
    private String floor;

    /**
     * 营业时间
     */
    private String businessHours;

    /**
     * 结算账户
     */
    private String settlementAccount;

    /**
     * 结算周期（DAILY/WEEKLY/MONTHLY）
     */
    private String settlementCycle;

    /**
     * 手续费率
     */
    private BigDecimal commissionRate;

    /**
     * 单笔最大限额
     */
    private BigDecimal maxAmountPerTransaction;

    /**
     * 日累计最大限额
     */
    private BigDecimal maxAmountPerDay;

    /**
     * 备注
     */
    private String remark;
}