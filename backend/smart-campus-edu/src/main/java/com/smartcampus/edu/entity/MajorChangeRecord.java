package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 转专业记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 学籍异动管理 - 转专业记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("major_change_record")
public class MajorChangeRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号（冗余字段）
     */
    private String studentNo;

    /**
     * 原专业ID
     */
    private Long oldMajorId;

    /**
     * 原专业名称
     */
    private String oldMajorName;

    /**
     * 新专业ID
     */
    private Long newMajorId;

    /**
     * 新专业名称
     */
    private String newMajorName;

    /**
     * 转专业原因
     */
    private String reason;

    /**
     * 附件URL（申请材料）
     */
    private String attachmentUrl;

    /**
     * 审批状态（0-待审批/1-已通过/2-已拒绝）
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
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 生效时间（审批通过后）
     */
    private LocalDateTime effectiveTime;

    /**
     * 学分转换规则（JSON格式，记录学分如何转换）
     */
    private String creditTransferRule;

    /**
     * 备注
     */
    private String remark;
}
