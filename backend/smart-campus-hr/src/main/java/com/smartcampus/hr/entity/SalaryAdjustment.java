package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 薪资调整记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_salary_adjustment")
public class SalaryAdjustment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 原工资
     */
    private BigDecimal oldSalary;

    /**
     * 新工资
     */
    private BigDecimal newSalary;

    /**
     * 调整原因
     */
    private String adjustmentReason;

    /**
     * 审批状态（0-待审批，1-已通过，2-已拒绝）
     */
    private Integer approvalStatus;

    /**
     * 审批人
     */
    private String approver;

    /**
     * 审批意见
     */
    private String approveComments;

    /**
     * 生效日期
     */
    private LocalDate effectiveDate;
}
