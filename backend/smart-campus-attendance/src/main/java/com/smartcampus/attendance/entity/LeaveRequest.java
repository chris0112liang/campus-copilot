package com.smartcampus.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 管理学生请假申请、审批流程
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_leave_request")
public class LeaveRequest extends BaseEntity {

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 请假类型: PERSONAL(事假), SICK(病假), OFFICIAL(公假)
     */
    private String leaveType;

    /**
     * 请假开始时间
     */
    private LocalDateTime startTime;

    /**
     * 请假结束时间
     */
    private LocalDateTime endTime;

    /**
     * 请假天数（支持0.5天）
     */
    private BigDecimal leaveDays;

    /**
     * 请假原因
     */
    private String reason;

    /**
     * 附件ID列表（逗号分隔，如医院证明）
     */
    private String attachmentIds;

    /**
     * 审批状态: PENDING(待审批), APPROVED(已通过), REJECTED(已拒绝), CANCELLED(已取消)
     */
    private String status;

    /**
     * 审批人ID（辅导员/班主任）
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approveTime;

    /**
     * 审批意见
     */
    private String approveComment;

    /**
     * 是否已使用（是否已关联考勤记录）
     */
    private Boolean isUsed;

    /**
     * 已使用次数（可能请假多节课）
     */
    private Integer usedCount;
}
