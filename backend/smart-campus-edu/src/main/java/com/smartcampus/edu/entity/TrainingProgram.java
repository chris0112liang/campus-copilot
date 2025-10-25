package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 培养方案实体
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 定义专业的培养方案，包括学分要求、课程体系等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_training_program")
public class TrainingProgram extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 培养方案ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 方案名称
     */
    @TableField("name")
    private String name;

    /**
     * 专业ID
     */
    @TableField("major_id")
    private Long majorId;

    /**
     * 培养层次（本科、专科、研究生）
     */
    @TableField("education_level")
    private String educationLevel;

    /**
     * 学制（年）
     */
    @TableField("study_period")
    private Integer studyPeriod;

    /**
     * 授予学位门类
     */
    @TableField("degree_type")
    private String degreeType;

    /**
     * 总学分要求
     */
    @TableField("total_credits_required")
    private BigDecimal totalCreditsRequired;

    /**
     * 必修学分要求
     */
    @TableField("required_credits")
    private BigDecimal requiredCredits;

    /**
     * 选修学分要求
     */
    @TableField("elective_credits")
    private BigDecimal electiveCredits;

    /**
     * 实践学分要求
     */
    @TableField("practice_credits")
    private BigDecimal practiceCredits;

    /**
     * 创新学分要求
     */
    @TableField("innovation_credits")
    private BigDecimal innovationCredits;

    /**
     * 毕业要求（GPA、英语等级等）
     */
    @TableField("graduation_requirements")
    private String graduationRequirements;

    /**
     * 方案状态（0-草稿，1-生效，2-历史）
     */
    @TableField("status")
    private Integer status;

    /**
     * 生效学年
     */
    @TableField("effective_year")
    private String effectiveYear;

    /**
     * 失效学年
     */
    @TableField("expiry_year")
    private String expiryYear;

    /**
     * 制定人
     */
    @TableField("creator_id")
    private Long creatorId;

    /**
     * 审核人
     */
    @TableField("reviewer_id")
    private Long reviewerId;

    /**
     * 审核时间
     */
    @TableField("review_time")
    private LocalDateTime reviewTime;

    /**
     * 审核意见
     */
    @TableField("review_comment")
    private String reviewComment;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 排序字段
     */
    @TableField("sort_order")
    private Integer sortOrder;
}