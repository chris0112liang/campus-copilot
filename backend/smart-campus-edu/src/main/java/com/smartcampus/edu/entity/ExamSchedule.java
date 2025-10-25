package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 考试排期实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 表示智能排考生成的考试排期信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_exam_schedule")
public class ExamSchedule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 考试ID
     */
    private Long examId;

    /**
     * 学期（如 "2025-1"）
     */
    private String semester;

    /**
     * 考试日期时间
     */
    private LocalDateTime examDateTime;

    /**
     * 考试日期（从 examDateTime 提取）
     */
    private LocalDate examDate;

    /**
     * 开始时间（从 examDateTime 提取）
     */
    private LocalTime startTime;

    /**
     * 结束时间（根据考试时长计算）
     */
    private LocalTime endTime;

    /**
     * 考场ID（教室ID）
     */
    private Long classroomId;

    /**
     * 考场名称（冗余字段）
     */
    private String classroomName;

    /**
     * 监考教师ID列表（JSON数组，如 "[1,2]"）
     */
    private String invigilators;

    /**
     * 考试状态（0-未开始，1-进行中，2-已结束，3-已取消）
     */
    private Integer status;

    /**
     * 考生人数
     */
    private Integer studentCount;

    /**
     * 教室容量
     */
    private Integer classroomCapacity;

    /**
     * 排考算法版本（如 "GA-v1.0"）
     */
    private String algorithmVersion;

    /**
     * 排考时间
     */
    private LocalDateTime scheduledAt;

    /**
     * 适应度分数
     */
    private Double fitnessScore;

    /**
     * 备注
     */
    private String remark;
}
