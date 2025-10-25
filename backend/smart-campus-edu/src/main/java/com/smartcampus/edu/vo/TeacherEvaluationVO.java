package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师评价VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教师评价详细信息视图对象
 */
@Data
public class TeacherEvaluationVO {

    /**
     * 评价ID
     */
    private Long id;

    /**
     * 教师ID
     */
    private Long teacherId;

    /**
     * 教师姓名
     */
    private String teacherName;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名（匿名时不显示）
     */
    private String studentName;

    /**
     * 总体评分
     */
    private Integer score;

    /**
     * 教学态度评分
     */
    private Integer attitudeScore;

    /**
     * 教学内容评分
     */
    private Integer contentScore;

    /**
     * 教学方法评分
     */
    private Integer methodScore;

    /**
     * 评价内容
     */
    private String comment;

    /**
     * 学期
     */
    private String semester;

    /**
     * 是否匿名
     */
    private Integer anonymous;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
