package com.smartcampus.card.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商户VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data

public class MerchantVO implements Serializable {

    /**
     * ID
     */
    private Long id;

    /**
     * 商户编号
     */
    private String merchantCode;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 商户类型
     */
    private String merchantType;

    /**
     * 商户类型名称
     */
    private String merchantTypeName;

    /**
     * 状态
     */
    private String status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 地址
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
     * 结算周期
     */
    private String settlementCycle;

    /**
     * 结算周期名称
     */
    private String settlementCycleName;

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
     * 今日交易笔数
     */
    private Integer todayTransactionCount;

    /**
     * 今日交易金额
     */
    private BigDecimal todayTransactionAmount;

    /**
     * 本月交易笔数
     */
    private Integer monthlyTransactionCount;

    /**
     * 本月交易金额
     */
    private BigDecimal monthlyTransactionAmount;

    /**
     * 绑定的终端列表
     */
    private List<String> terminals;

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