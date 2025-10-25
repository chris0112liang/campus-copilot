package com.smartcampus.edu.dto;

import lombok.Data;

import java.util.Map;

/**
 * 成绩统计DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 课程成绩统计数据传输对象
 */
@Data
public class ScoreStatisticsDTO {

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 课程编码
     */
    private String courseCode;

    /**
     * 学期
     */
    private String semester;

    /**
     * 总人数（选课人数）
     */
    private Integer totalStudents;

    /**
     * 已录入成绩人数
     */
    private Integer gradedStudents;

    /**
     * 平均分
     */
    private Double averageScore;

    /**
     * 最高分
     */
    private Double maxScore;

    /**
     * 最低分
     */
    private Double minScore;

    /**
     * 及格率（≥60分）
     */
    private Double passRate;

    /**
     * 优秀率（≥90分）
     */
    private Double excellentRate;

    /**
     * 良好率（80-89分）
     */
    private Double goodRate;

    /**
     * 中等率（70-79分）
     */
    private Double mediumRate;

    /**
     * 及格率（60-69分）
     */
    private Double passOnlyRate;

    /**
     * 不及格率（<60分）
     */
    private Double failRate;

    /**
     * 成绩分布（按分数段统计）
     * key: 分数段（如"0-59", "60-69"等）
     * value: 该分数段人数
     */
    private Map<String, Integer> scoreDistribution;
}
