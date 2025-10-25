package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.WeekScheduleVO;

/**
 * 课表导出服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 4: 课表生成与导出
 */
public interface ScheduleExportService {
    
    /**
     * 生成学生课表
     *
     * @param studentId 学生ID
     * @param semester 学期
     * @return 周课表
     */
    WeekScheduleVO generateStudentSchedule(Long studentId, String semester);
    
    /**
     * 生成班级课表
     *
     * @param classId 班级ID
     * @param semester 学期
     * @return 周课表
     */
    WeekScheduleVO generateClassSchedule(Long classId, String semester);
    
    /**
     * 生成教师课表
     *
     * @param teacherId 教师ID
     * @param semester 学期
     * @return 周课表
     */
    WeekScheduleVO generateTeacherSchedule(Long teacherId, String semester);
    
    /**
     * 导出Excel格式
     *
     * @param schedule 周课表
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(WeekScheduleVO schedule);
    
    /**
     * 导出PDF格式
     *
     * @param schedule 周课表
     * @return PDF文件字节数组
     */
    byte[] exportToPdf(WeekScheduleVO schedule);
    
    /**
     * 导出iCal格式
     *
     * @param schedule 周课表
     * @return iCal格式字符串
     */
    String exportToICal(WeekScheduleVO schedule);
}
