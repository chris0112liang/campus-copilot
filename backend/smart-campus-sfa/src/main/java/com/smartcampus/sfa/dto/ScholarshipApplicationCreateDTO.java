package com.smartcampus.sfa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建奖学金申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "创建奖学金申请DTO")
public class ScholarshipApplicationCreateDTO {

    @NotNull(message = "奖学金ID不能为空")
    @Schema(description = "奖学金ID")
    private Long scholarshipId;

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID")
    private Long studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Schema(description = "学生姓名")
    private String studentName;

    @NotBlank(message = "学号不能为空")
    @Schema(description = "学号")
    private String studentNo;

    @NotNull(message = "专业ID不能为空")
    @Schema(description = "专业ID")
    private Long majorId;

    @NotBlank(message = "专业名称不能为空")
    @Schema(description = "专业名称")
    private String majorName;

    @NotNull(message = "班级ID不能为空")
    @Schema(description = "班级ID")
    private Long classId;

    @NotBlank(message = "班级名称不能为空")
    @Schema(description = "班级名称")
    private String className;

    @NotNull(message = "绩点不能为空")
    @DecimalMin(value = "0.0", message = "绩点不能小于0")
    @DecimalMax(value = "4.0", message = "绩点不能大于4.0")
    @Schema(description = "平均绩点")
    private BigDecimal gpa;

    @NotNull(message = "综合测评分数不能为空")
    @DecimalMin(value = "0.0", message = "综合测评分数不能小于0")
    @DecimalMax(value = "100.0", message = "综合测评分数不能大于100")
    @Schema(description = "综合测评分数")
    private BigDecimal evaluationScore;

    @NotNull(message = "成绩排名不能为空")
    @Min(value = 1, message = "成绩排名必须大于0")
    @Schema(description = "成绩排名")
    private Integer gradeRank;

    @NotNull(message = "班级总人数不能为空")
    @Min(value = 1, message = "班级总人数必须大于0")
    @Schema(description = "班级总人数")
    private Integer classTotalCount;

    @NotBlank(message = "申请理由不能为空")
    @Size(max = 500, message = "申请理由不能超过500字")
    @Schema(description = "申请理由")
    private String reason;

    @Schema(description = "证明材料（文件路径，逗号分隔）")
    private String attachments;
}
