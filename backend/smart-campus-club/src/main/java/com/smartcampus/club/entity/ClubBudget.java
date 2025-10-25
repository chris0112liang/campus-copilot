package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 社团预算实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团年度预算信息，包括总预算、已使用预算、剩余预算等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("club_budget")
public class ClubBudget extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 社团ID
     */
    private Long clubId;

    /**
     * 年度
     */
    private Integer year;

    /**
     * 总预算
     */
    private BigDecimal totalBudget;

    /**
     * 已使用预算
     */
    private BigDecimal usedBudget;

    /**
     * 剩余预算
     */
    private BigDecimal remainingBudget;

    /**
     * 预算说明
     */
    private String budgetDescription;

    /**
     * 状态（0-待审批，1-已批准，2-已拒绝）
     */
    private Integer status;

    /**
     * 驳回原因
     */
    private String rejectReason;

    /**
     * 备注
     */
    private String remark;
}
