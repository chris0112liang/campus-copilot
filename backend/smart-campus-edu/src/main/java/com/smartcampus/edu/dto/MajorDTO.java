package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 专业信息DTO（创建/更新）
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业创建和更新时的数据传输对象，包含完整的字段校验
 */
@Data
@Schema(description = "专业信息DTO")
public class MajorDTO {

    @Schema(description = "专业ID（更新时必填）")
    private Long id;

    @NotBlank(message = "专业编码不能为空")
    @Schema(description = "专业编码（唯一）", example = "CS001")
    private String majorCode;

    @NotBlank(message = "专业名称不能为空")
    @Schema(description = "专业名称", example = "计算机科学与技术")
    private String majorName;

    @Schema(description = "所属院系", example = "信息工程学院")
    private String faculty;

    @Schema(description = "学位类型（本科/专科/硕士/博士）", example = "本科")
    private String degreeType;

    @NotNull(message = "学制不能为空")
    @Min(value = 1, message = "学制不能小于1年")
    @Schema(description = "学制（年）", example = "4")
    private Integer duration;

    @Schema(description = "专业简介", example = "培养具有扎实计算机理论基础和工程实践能力的高级人才")
    private String description;

    @Min(value = 0, message = "招生计划不能为负数")
    @Schema(description = "年度招生计划", example = "120")
    private Integer enrollmentPlan;

    @Min(value = 0, message = "总学分不能为负数")
    @Schema(description = "总学分要求", example = "160")
    private Integer totalCredits;

    @Min(value = 0, message = "必修学分不能为负数")
    @Schema(description = "必修学分", example = "120")
    private Integer requiredCredits;

    @Min(value = 0, message = "选修学分不能为负数")
    @Schema(description = "选修学分", example = "40")
    private Integer electiveCredits;

    @Schema(description = "状态（1-启用，0-停用）", example = "1")
    private Integer status;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "备注")
    private String remark;
}
