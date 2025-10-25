package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 成绩视图对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "成绩视图对象")
public class ScoreVO {

    @Schema(description = "成绩ID")
    private Long id;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "平时成绩")
    private BigDecimal usualScore;

    @Schema(description = "考试成绩")
    private BigDecimal examScore;

    @Schema(description = "总评成绩")
    private BigDecimal totalScore;

    @Schema(description = "成绩等级")
    private String grade;

    @Schema(description = "绩点")
    private BigDecimal gpa;

    @Schema(description = "发布状态（0-未发布，1-已发布）")
    private Integer status;

    @Schema(description = "教师评语")
    private String comment;
}