package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动报名实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学生活动报名记录，包括报名信息、审核状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_enrollment")
public class ActivityEnrollment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学生手机号
     */
    private String studentPhone;

    /**
     * 报名理由
     */
    private String enrollReason;

    /**
     * 状态（0-待审核，1-已通过，2-已拒绝，3-已取消）
     *
     * @see com.smartcampus.club.enums.EnrollmentStatus
     */
    private Integer status;

    /**
     * 报名时间
     */
    private LocalDateTime enrollTime;

    /**
     * 审核时间
     */
    private LocalDateTime approvalTime;

    /**
     * 拒绝原因（审核不通过时填写）
     */
    private String rejectReason;

    /**
     * 备注
     */
    private String remark;
}
