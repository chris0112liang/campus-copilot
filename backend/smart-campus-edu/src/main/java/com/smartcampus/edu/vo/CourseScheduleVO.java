package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalTime;

/**
 * 课程时间表视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class CourseScheduleVO {

    /**
     * 主键ID
     */
    private Long id;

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
     * 教师姓名
     */
    private String teacherName;

    /**
     * 学分
     */
    private Integer credit;

    /**
     * 学期
     */
    private String semester;

    /**
     * 星期几（1-7）
     */
    private Integer weekDay;

    /**
     * 星期几（中文，如：周一）
     */
    private String weekDayName;

    /**
     * 开始周次
     */
    private Integer startWeek;

    /**
     * 结束周次
     */
    private Integer endWeek;

    /**
     * 开始时间
     */
    private LocalTime startTime;

    /**
     * 结束时间
     */
    private LocalTime endTime;

    /**
     * 教室名称
     */
    private String classroom;

    /**
     * 教学楼
     */
    private String building;

    /**
     * 备注
     */
    private String remark;
}
