package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 薪资记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_salary")
public class Salary extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 年份
     */
    private Integer salaryYear;

    /**
     * 月份
     */
    private Integer salaryMonth;

    /**
     * 基本工资
     */
    private BigDecimal basicSalary;

    /**
     * 绩效奖金
     */
    private BigDecimal performanceBonus;

    /**
     * 补贴
     */
    private BigDecimal allowance;

    /**
     * 加班费
     */
    private BigDecimal overtimePay;

    /**
     * 社保
     */
    private BigDecimal socialInsurance;

    /**
     * 公积金
     */
    private BigDecimal housingFund;

    /**
     * 个税
     */
    private BigDecimal taxAmount;

    /**
     * 实发工资
     */
    private BigDecimal actualSalary;

    /**
     * 发放状态（0-待发放，1-已发放）
     */
    private Integer paymentStatus;

    /**
     * 备注
     */
    private String remark;
}
