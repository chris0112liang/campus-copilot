package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 培训报名实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_training_registration")
public class TrainingRegistration extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 培训计划ID
     */
    private Long trainingPlanId;

    /**
     * 员工ID
     */
    private Long employeeId;

    /**
     * 报名时间
     */
    private LocalDateTime registrationDate;

    /**
     * 审批状态（0-待审批，1-已通过，2-已拒绝）
     */
    private Integer approvalStatus;

    /**
     * 签到状态（0-未签到，1-已签到，2-缺席）
     */
    private Integer attendanceStatus;

    /**
     * 考试成绩
     */
    private BigDecimal examScore;

    /**
     * 满意度评分
     */
    private BigDecimal satisfactionScore;

    /**
     * 评价
     */
    private String comments;
}
