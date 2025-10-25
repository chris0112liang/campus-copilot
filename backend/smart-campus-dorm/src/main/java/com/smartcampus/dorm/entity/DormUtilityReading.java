package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 水电费抄表记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_utility_reading")
public class DormUtilityReading extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long roomId;
    private LocalDate readingDate;
    private Integer utilityType;
    private BigDecimal currentReading;
    private BigDecimal previousReading;
    private BigDecimal usage;
    private Long readerId;
    private String readerName;
    private String remark;
}
