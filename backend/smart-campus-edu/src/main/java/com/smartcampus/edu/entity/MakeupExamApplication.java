package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 补考/缓考申请实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 补考/缓考申请记录
 */
@Data
@TableName("makeup_exam_application")
public class MakeupExamApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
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
     * 课程ID
     */
    private Long courseId;

    /**
     * 考试ID
     */
    private Long examId;

    /**
     * 原始成绩（期末考试成绩）
     */
    private BigDecimal originalScore;

    /**
     * 考试类型（1-补考/2-缓考）
     */
    private Integer examType;

    /**
     * 申请原因
     */
    private String reason;

    /**
     * 附件URL（证明材料，如病假条）
     */
    private String attachmentUrl;

    /**
     * 审批状态（0-待审批/1-通过/2-拒绝）
     */
    private Integer approvalStatus;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 审批人姓名
     */
    private String approverName;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 补考/缓考成绩
     */
    private BigDecimal makeupScore;

    /**
     * 最终成绩
     * - 补考：最高60分
     * - 缓考：按实际成绩计算
     */
    private BigDecimal finalScore;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;
}
