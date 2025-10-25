package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * 水电费账单实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_utility_bill")
public class DormUtilityBill extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long roomId;
    private YearMonth billingMonth;
    private Integer utilityType;
    private BigDecimal usage;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private Integer status;
    private LocalDateTime paymentTime;
    private String paymentMethod;
    private String remark;
}
