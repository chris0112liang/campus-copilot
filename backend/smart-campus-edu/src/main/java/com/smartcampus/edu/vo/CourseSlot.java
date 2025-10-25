package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalTime;

/**
 * 课程时间段
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出
 */
@Data
public class CourseSlot {
    
    /**
     * 第几节课（1-12节）
     */
    private Integer slotNumber;
    
    /**
     * 开始时间
     */
    private LocalTime startTime;
    
    /**
     * 结束时间
     */
    private LocalTime endTime;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 教师姓名
     */
    private String teacherName;
    
    /**
     * 教室名称
     */
    private String classroomName;
}
