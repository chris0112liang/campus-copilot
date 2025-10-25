package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩修改申请实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 教师申请修改成绩的审批记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_score_modification_request")
public class ScoreModificationRequest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 申请编号（唯一，格式：SM{yyyyMMdd}{4位序号}）
     */
    private String requestNo;

    /**
     * 成绩ID
     */
    private Long scoreId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 原成绩
     */
    private BigDecimal oldScore;

    /**
     * 新成绩
     */
    private BigDecimal newScore;

    /**
     * 修改原因
     */
    private String reason;

    /**
     * 证明材料URL（可选）
     */
    private String attachmentUrl;

    /**
     * 申请人ID（教师ID）
     */
    private Long applicantId;

    /**
     * 申请人姓名
     */
    private String applicantName;

    /**
     * 状态（0-待审批，1-已通过，2-已拒绝）
     */
    private Integer status;

    /**
     * 审批级别（0-待系主任/1-待教务处/2-已完成）
     */
    private Integer approvalLevel;

    /**
     * 工作流实例ID（Flowable）
     */
    private String workflowInstanceId;

    /**
     * 申请时间
     */
    private LocalDateTime requestTime;

    /**
     * 完成时间
     */
    private LocalDateTime completedTime;
}
