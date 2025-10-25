package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入职记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_employee_onboarding")
public class EmployeeOnboarding extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 入职日期
     */
    private LocalDate onboardingDate;

    /**
     * 部门ID
     */
    private Long departmentId;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 试用期月数
     */
    private Integer probationMonths;

    /**
     * 入职状态（0-待审核，1-已通过，2-已拒绝）
     */
    private Integer onboardingStatus;

    /**
     * 审批人
     */
    private String approver;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveComments;
}
