package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * 课程时间表实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示课程的上课时间安排，包括星期、周次、时间段、教室等信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course_schedule")
public class CourseSchedule extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 课程ID（外键关联edu_course）
     */
    private Long courseId;

    /**
     * 学期（如：2025-1表示2025年第1学期）
     */
    private String semester;

    /**
     * 授课教师ID（用于权限控制和成绩录入验证）
     */
    private Long teacherId;

    /**
     * 星期几（1-7，1表示周一，7表示周日）
     */
    private Integer weekDay;

    /**
     * 开始周次（第几周开始上课，默认第1周）
     */
    private Integer startWeek;

    /**
     * 结束周次（第几周结束，默认第18周）
     */
    private Integer endWeek;

    /**
     * 开始时间（如：08:00）
     */
    private LocalTime startTime;

    /**
     * 结束时间（如：09:40）
     */
    private LocalTime endTime;

    /**
     * 教室ID（外键关联edu_classroom，可为空）
     */
    private Long classroomId;

    /**
     * 教室名称（如：A101）
     */
    private String classroom;

    /**
     * 教学楼（如：教学楼A栋）
     */
    private String building;

    /**
     * 备注
     */
    private String remark;
}
