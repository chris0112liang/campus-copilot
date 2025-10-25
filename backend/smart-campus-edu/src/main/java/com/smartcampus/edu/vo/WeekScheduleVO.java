package com.smartcampus.edu.vo;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 周课表VO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出
 */
@Data
public class WeekScheduleVO {
    
    /**
     * 课表标题
     */
    private String title;
    
    /**
     * 学期
     */
    private String semester;
    
    /**
     * 周次
     */
    private Integer weekNumber;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 每日课程列表
     */
    private List<DaySchedule> days;
    
    /**
     * 课程安排映射（按星期几分组）
     */
    private Map<Integer, List<CourseScheduleVO>> schedules;
    
    /**
     * 统计信息
     */
    private Statistics statistics;
    
    /**
     * 统计信息内部类
     */
    @Data
    public static class Statistics {
        /**
         * 课程总数
         */
        private Integer courseCount;
        
        /**
         * 总课时数
         */
        private Integer totalHours;
        
        /**
         * 平均每天课时
         */
        private Double averageHoursPerDay;
        
        /**
         * 最早上课时间
         */
        private String earliestTime;
        
        /**
         * 最晚下课时间
         */
        private String latestTime;
        
        /**
         * 最忙的一天
         */
        private String busiestDay;
        
        /**
         * 最忙一天的课时数
         */
        private Integer busiestDayHours;
    }
}
