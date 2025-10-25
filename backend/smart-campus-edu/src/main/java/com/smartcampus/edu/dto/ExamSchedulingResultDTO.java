package com.smartcampus.edu.dto;

import com.smartcampus.edu.entity.ExamSchedule;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 智能排考结果DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 智能排考的输出结果
 */
@Data
@Schema(description = "智能排考结果")
public class ExamSchedulingResultDTO {

    @Schema(description = "是否成功", example = "true")
    private boolean success;

    @Schema(description = "错误消息（失败时）", example = "")
    private String errorMessage;

    @Schema(description = "总考试数", example = "20")
    private int totalExamCount;

    @Schema(description = "已排考数", example = "18")
    private int scheduledCount;

    @Schema(description = "最优适应度", example = "95.5")
    private double bestFitness;

    @Schema(description = "总冲突率（0.00-1.00）", example = "0.05")
    private double conflictRate;

    @Schema(description = "学生冲突率（0.00-1.00）", example = "0.03")
    private double studentConflictRate;

    @Schema(description = "教室冲突率（0.00-1.00）", example = "0.00")
    private double classroomConflictRate;

    @Schema(description = "监考教师冲突率（0.00-1.00）", example = "0.02")
    private double invigilatorConflictRate;

    @Schema(description = "迭代次数", example = "100")
    private int generations;

    @Schema(description = "执行时间（毫秒）", example = "3500")
    private long executionTimeMs;

    @Schema(description = "排考方案列表")
    private List<ExamSchedule> schedules = new ArrayList<>();

    @Schema(description = "冲突列表")
    private List<String> conflicts = new ArrayList<>();

    @Schema(description = "排考质量评级（A/B/C/D/F）", example = "A")
    private String qualityGrade;

    @Schema(description = "排考建议")
    private String suggestions;
}
