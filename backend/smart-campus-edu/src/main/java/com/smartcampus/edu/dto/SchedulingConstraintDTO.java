package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 排考约束配置DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 智能排考的高级约束配置
 */
@Data
@Schema(description = "排考约束配置")
public class SchedulingConstraintDTO {

    @Schema(description = "教师ID（用于单个教师偏好设置）")
    private Long teacherId;

    @Schema(description = "偏好星期几（1-7）")
    private Integer preferredWeekDay;

    @Schema(description = "偏好开始时间")
    private LocalTime preferredStartTime;

    @Schema(description = "偏好结束时间")
    private LocalTime preferredEndTime;

    @Schema(description = "是否启用教师偏好时间约束", example = "true")
    private Boolean enableTeacherPreference = false;

    @Schema(description = "教师偏好时间权重（0.0-1.0）", example = "0.5")
    private Double teacherPreferenceWeight = 0.5;

    @Schema(description = "教师偏好时间配置（teacherId -> preferredTimeSlots）")
    private Map<Long, List<String>> teacherPreferences = new HashMap<>();

    @Schema(description = "是否启用考试连续性约束", example = "true")
    private Boolean enableExamContinuity = false;

    @Schema(description = "同一课程考试最小间隔天数", example = "7")
    private Integer minDaysBetweenExams = 7;

    @Schema(description = "是否启用教室设备匹配", example = "true")
    private Boolean enableEquipmentMatching = false;

    @Schema(description = "考试所需设备配置（examId -> requiredEquipment）")
    private Map<Long, List<String>> examEquipmentRequirements = new HashMap<>();

    @Schema(description = "是否启用智能监考分配", example = "true")
    private Boolean enableSmartInvigilatorAssignment = false;

    @Schema(description = "每场考试最少监考教师数", example = "2")
    private Integer minInvigilatorsPerExam = 2;

    @Schema(description = "每场考试最多监考教师数", example = "3")
    private Integer maxInvigilatorsPerExam = 3;

    @Schema(description = "监考教师每天最多监考次数", example = "2")
    private Integer maxInvigilationsPerDay = 2;

    @Schema(description = "是否启用多目标优化", example = "false")
    private Boolean enableMultiObjectiveOptimization = false;

    @Schema(description = "教室利用率权重", example = "0.3")
    private Double classroomUtilizationWeight = 0.3;

    @Schema(description = "冲突最小化权重", example = "0.7")
    private Double conflictMinimizationWeight = 0.7;
}
