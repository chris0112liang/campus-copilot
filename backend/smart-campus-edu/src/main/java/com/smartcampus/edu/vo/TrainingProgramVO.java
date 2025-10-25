package com.smartcampus.edu.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 培养方案视图对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案列表展示对象
 */
@Data
public class TrainingProgramVO {

    /**
     * 培养方案ID
     */
    private Long id;

    /**
     * 方案名称
     */
    private String name;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 培养层次
     */
    private String educationLevel;

    /**
     * 学制
     */
    private Integer studyPeriod;

    /**
     * 授予学位门类
     */
    private String degreeType;

    /**
     * 总学分要求
     */
    private BigDecimal totalCreditsRequired;

    /**
     * 必修学分要求
     */
    private BigDecimal requiredCredits;

    /**
     * 选修学分要求
     */
    private BigDecimal electiveCredits;

    /**
     * 实践学分要求
     */
    private BigDecimal practiceCredits;

    /**
     * 创新学分要求
     */
    private BigDecimal innovationCredits;

    /**
     * 毕业要求
     */
    private String graduationRequirements;

    /**
     * 状态（0-草稿，1-审核中，2-已审核，3-已发布，4-已停用）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusText;

    /**
     * 生效学年
     */
    private String effectiveYear;

    /**
     * 失效学年
     */
    private String expiryYear;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 创建人姓名
     */
    private String creatorName;

    /**
     * 审核人姓名
     */
    private String reviewerName;

    /**
     * 审核时间
     */
    private LocalDateTime reviewTime;

    /**
     * 审核意见
     */
    private String reviewComment;

    /**
     * 备注
     */
    private String remark;
}