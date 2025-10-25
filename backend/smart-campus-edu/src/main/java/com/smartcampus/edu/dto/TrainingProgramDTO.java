package com.smartcampus.edu.dto;

import com.smartcampus.edu.entity.TrainingProgramCourse;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 培养方案数据传输对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案创建和更新的入参对象
 */
@Data
public class TrainingProgramDTO {

    /**
     * 方案名称
     */
    @NotBlank(message = "方案名称不能为空")
    private String name;

    /**
     * 专业ID
     */
    @NotNull(message = "专业不能为空")
    private Long majorId;

    /**
     * 培养层次（本科、专科、研究生）
     */
    @NotBlank(message = "培养层次不能为空")
    private String educationLevel;

    /**
     * 学制（年）
     */
    @NotNull(message = "学制不能为空")
    private Integer studyPeriod;

    /**
     * 授予学位门类
     */
    private String degreeType;

    /**
     * 总学分要求
     */
    @NotNull(message = "总学分要求不能为空")
    private BigDecimal totalCreditsRequired;

    /**
     * 必修学分要求
     */
    @NotNull(message = "必修学分要求不能为空")
    private BigDecimal requiredCredits;

    /**
     * 选修学分要求
     */
    @NotNull(message = "选修学分要求不能为空")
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
     * 毕业要求（GPA、英语等级等）
     */
    private String graduationRequirements;

    /**
     * 生效学年
     */
    private String effectiveYear;

    /**
     * 失效学年
     */
    private String expiryYear;

    /**
     * 创建人ID
     */
    private Long creatorId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 课程列表
     */
    private List<TrainingProgramCourse> courses;
}