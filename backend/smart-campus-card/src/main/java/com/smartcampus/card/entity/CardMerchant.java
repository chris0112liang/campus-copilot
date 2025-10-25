package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商户信息实体类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 管理一卡通消费商户信息，如食堂、超市、打印店等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("card_merchant")

public class CardMerchant extends BaseEntity {

    /**
     * 商户编号（唯一）
     */
    @TableField("merchant_code")
    private String merchantCode;

    /**
     * 商户名称
     */
    @TableField("merchant_name")
    private String merchantName;

    /**
     * 商户类型（CANTEEN-食堂，SUPERMARKET-超市，PRINT-打印店，LIBRARY-图书馆，OTHER-其他）
     */
    @TableField("merchant_type")
    private String merchantType;

    /**
     * 商户状态（ACTIVE-正常营业，INACTIVE-停业，SUSPENDED-暂停）
     */
    @TableField("status")
    private String status;

    /**
     * 联系人
     */
    @TableField("contact_person")
    private String contactPerson;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 商户地址
     */
    @TableField("address")
    private String address;

    /**
     * 所在楼栋
     */
    @TableField("building")
    private String building;

    /**
     * 楼层
     */
    @TableField("floor")
    private String floor;

    /**
     * 营业时间（如：08:00-22:00）
     */
    @TableField("business_hours")
    private String businessHours;

    /**
     * 结算账户
     */
    @TableField("settlement_account")
    private String settlementAccount;

    /**
     * 结算周期（DAILY-日结，WEEKLY-周结，MONTHLY-月结）
     */
    @TableField("settlement_cycle")
    private String settlementCycle;

    /**
     * 手续费率（百分比）
     */
    @TableField("commission_rate")
    private BigDecimal commissionRate;

    /**
     * 单笔最大限额
     */
    @TableField("max_amount_per_transaction")
    private BigDecimal maxAmountPerTransaction;

    /**
     * 日累计最大限额
     */
    @TableField("max_amount_per_day")
    private BigDecimal maxAmountPerDay;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}