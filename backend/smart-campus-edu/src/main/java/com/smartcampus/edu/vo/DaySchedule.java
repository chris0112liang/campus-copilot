package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 日课程
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出
 */
@Data
public class DaySchedule {
    
    /**
     * 星期几（星期一、星期二...）
     */
    private String dayOfWeek;
    
    /**
     * 日期
     */
    private LocalDate date;
    
    /**
     * 课程时间段列表
     */
    private List<CourseSlot> slots;
}
