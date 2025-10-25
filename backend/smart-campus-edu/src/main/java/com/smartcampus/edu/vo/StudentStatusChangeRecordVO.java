package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学籍状态变更记录VO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 返回给前端的状态变更记录信息
 */
@Data
public class StudentStatusChangeRecordVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 学生姓名（需要关联查询）
     */
    private String studentName;

    /**
     * 变更类型（枚举名称）
     */
    private String changeType;

    /**
     * 变更类型描述
     */
    private String changeTypeDesc;

    /**
     * 原状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer oldStatus;

    /**
     * 原状态名称
     */
    private String oldStatusName;

    /**
     * 新状态（1-在读/2-休学/3-退学/4-毕业）
     */
    private Integer newStatus;

    /**
     * 新状态名称
     */
    private String newStatusName;

    /**
     * 变更原因
     */
    private String reason;

    /**
     * 附件URL
     */
    private String attachmentUrl;

    /**
     * 审批状态（0-待审批/1-已通过/2-已拒绝/3-无需审批）
     */
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    private String approvalStatusName;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 操作人ID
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
     * 生效时间（审批通过后）
     */
    private LocalDateTime effectiveTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
