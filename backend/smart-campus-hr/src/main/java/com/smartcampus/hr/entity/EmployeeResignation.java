package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 离职记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_employee_resignation")
public class EmployeeResignation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 离职类型（0-主动离职，1-劝退，2-开除）
     */
    private Integer resignationType;

    /**
     * 离职日期
     */
    private LocalDate resignationDate;

    /**
     * 申请日期
     */
    private LocalDate applyDate;

    /**
     * 离职原因
     */
    private String reason;

    /**
     * 交接状态（0-待交接，1-已交接）
     */
    private Integer handoverStatus;

    /**
     * 结算状态（0-待结算，1-已结算）
     */
    private Integer settlementStatus;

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
}
