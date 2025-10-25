package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 员工档案实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_employee")
public class Employee extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 工号（唯一）
     */
    private String employeeCode;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 部门ID
     */
    private Long departmentId;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 入职日期
     */
    private LocalDate hireDate;

    /**
     * 试用期结束日期
     */
    private LocalDate probationEndDate;

    /**
     * 员工状态（0-试用期，1-正式，2-离职）
     */
    private Integer employeeStatus;

    /**
     * 员工类型（0-全职，1-兼职，2-实习）
     */
    private Integer employeeType;

    /**
     * 合同开始日期
     */
    private LocalDate contractStartDate;

    /**
     * 合同结束日期
     */
    private LocalDate contractEndDate;

    /**
     * 备注
     */
    private String remark;
}
