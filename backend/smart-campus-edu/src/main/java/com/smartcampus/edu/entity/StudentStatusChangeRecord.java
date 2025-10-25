package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 学籍状态变更记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学籍状态变更记录，支持状态机流转、审批流程
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_status_change_record")
public class StudentStatusChangeRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号（冗余字段，方便查询）
     */
    private String studentNo;

    /**
     * 变更类型（枚举名称）
     * ENROLL_TO_LEAVE: 在读→休学
     * LEAVE_TO_ENROLL: 休学→在读（复学）
     * ENROLL_TO_DROP: 在读→退学
     * ENROLL_TO_GRADUATE: 在读→毕业
     * LEAVE_TO_DROP: 休学→退学
     */
    private String changeType;

    /**
     * 原状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer oldStatus;

    /**
     * 新状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer newStatus;

    /**
     * 变更原因
     */
    private String reason;

    /**
     * 附件URL（证明材料，如病历、休学申请书等）
     */
    private String attachmentUrl;

    /**
     * 审批状态（0-待审批/1-已通过/2-已拒绝/3-无需审批）
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 操作人ID（申请人）
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 变更时间（申请时间）
     */
    private LocalDateTime changeTime;

    /**
     * 生效时间（审批通过后自动设置）
     */
    private LocalDateTime effectiveTime;
}
