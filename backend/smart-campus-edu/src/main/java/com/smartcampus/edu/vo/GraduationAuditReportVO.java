package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 毕业审核报告VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 详细的毕业审核报告，包含所有检查项和改进建议
 */
@Data
@Schema(description = "毕业审核报告")
public class GraduationAuditReportVO {

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "入学年份")
    private Integer enrollmentYear;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核结果（0-不通过，1-通过）")
    private Integer auditResult;

    @Schema(description = "审核结果文本")
    private String auditResultText;

    // ========== 检查项明细 ==========
    @Schema(description = "总学分检查")
    private CheckItemVO totalCreditsCheck;

    @Schema(description = "各类学分检查")
    private CheckItemVO categoryCreditsCheck;

    @Schema(description = "GPA检查")
    private CheckItemVO gpaCheck;

    @Schema(description = "必修课检查")
    private CheckItemVO requiredCoursesCheck;

    @Schema(description = "挂科检查")
    private CheckItemVO failedCoursesCheck;

    @Schema(description = "特殊要求检查")
    private CheckItemVO specialRequirementsCheck;

    // ========== 统计数据 ==========
    @Schema(description = "总学分")
    private BigDecimal totalCredits;

    @Schema(description = "要求总学分")
    private Integer totalCreditsRequired;

    @Schema(description = "平均GPA")
    private BigDecimal avgGpa;

    @Schema(description = "最低GPA要求")
    private BigDecimal minGpaRequired;

    // ========== 改进建议 ==========
    @Schema(description = "改进建议列表")
    private List<String> improvementSuggestions;

    /**
     * 检查项VO
     */
    @Data
    @Schema(description = "检查项")
    public static class CheckItemVO {

        @Schema(description = "检查项名称")
        private String name;

        @Schema(description = "是否通过")
        private Boolean passed;

        @Schema(description = "检查详情")
        private String detail;

        @Schema(description = "不通过原因")
        private String reason;
    }
}
