package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教室预约实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示教室预约信息，包括预约时间、用途、审批状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_classroom_reservation")
public class ClassroomReservation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 教室ID（外键关联edu_classroom）
     */
    private Long classroomId;

    /**
     * 预约日期
     */
    private LocalDate reservationDate;

    /**
     * 开始节次（1-12）
     */
    private Integer periodStart;

    /**
     * 结束节次（1-12）
     */
    private Integer periodEnd;

    /**
     * 使用目的
     */
    private String purpose;

    /**
     * 活动名称
     */
    private String activityName;

    /**
     * 参与人数
     */
    private Integer participantCount;

    /**
     * 联系人
     */
    private String contactPerson;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 申请人ID
     */
    private Long applyBy;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 状态（0-待审批，1-已通过，2-已拒绝，3-已取消，4-已完成）
     */
    private Integer status;

    /**
     * 审批人ID
     */
    private Long approveBy;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveRemark;

    /**
     * 实际开始时间
     */
    private LocalDateTime actualStartTime;

    /**
     * 实际结束时间
     */
    private LocalDateTime actualEndTime;

    /**
     * 使用反馈
     */
    private String feedback;

    /**
     * 备注
     */
    private String remark;
}
