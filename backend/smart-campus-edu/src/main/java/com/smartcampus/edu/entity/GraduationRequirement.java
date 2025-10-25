package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 毕业要求配置实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 配置各专业的毕业学分要求、GPA要求等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_graduation_requirement")
public class GraduationRequirement extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 入学年份（如：2024）
     */
    private Integer enrollmentYear;

    /**
     * 总学分要求
     */
    private BigDecimal totalCreditsRequired;

    /**
     * 必修学分最低要求
     */
    private BigDecimal requiredCreditsMin;

    /**
     * 选修学分最低要求
     */
    private BigDecimal electiveCreditsMin;

    /**
     * 公共课学分最低要求
     */
    private BigDecimal publicCreditsMin;

    /**
     * 专业课学分最低要求
     */
    private BigDecimal majorCreditsMin;

    /**
     * 实践学分最低要求
     */
    private BigDecimal practiceCreditsMin;

    /**
     * 最低GPA要求
     */
    private BigDecimal minGpa;

    /**
     * 特殊要求（JSON格式）
     */
    private String specialRequirements;

    /**
     * 英语要求（如：英语四级通过）
     */
    private String englishRequirement;

    /**
     * 是否要求毕业论文
     */
    private Boolean thesisRequired;

    /**
     * 是否要求实习
     */
    private Boolean internshipRequired;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
