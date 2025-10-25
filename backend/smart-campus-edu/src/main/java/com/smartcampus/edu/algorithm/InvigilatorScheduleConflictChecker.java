package com.smartcampus.edu.algorithm;

import com.smartcampus.edu.entity.ExamSchedule;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 监考教师上课时间冲突检测器
 * 
 * @author BaSui
 * @date 2025-10-20
 * @description 检测监考教师是否在上课时间段被分配监考
 */
@Slf4j
public class InvigilatorScheduleConflictChecker {

    /**
     * 检测监考时间是否与教师上课时间冲突
     * 
     * @param examSchedule 考试排期
     * @param teacherScheduleMap 教师上课时间表（teacherId -> 上课时间列表）
     * @return true=有冲突，false=无冲突
     */
    public boolean hasConflict(ExamSchedule examSchedule, Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        if (examSchedule == null || examSchedule.getInvigilators() == null) {
            return false;
        }
        
        if (teacherScheduleMap == null || teacherScheduleMap.isEmpty()) {
            return false;
        }
        
        // 解析监考教师ID
        List<Long> invigilatorIds = parseInvigilatorIds(examSchedule.getInvigilators());
        if (invigilatorIds.isEmpty()) {
            return false;
        }
        
        LocalDateTime examTime = examSchedule.getExamDateTime();
        
        // 检查每个监考教师是否在该时间上课
        for (Long teacherId : invigilatorIds) {
            List<LocalDateTime> teachingTimes = teacherScheduleMap.get(teacherId);
            if (teachingTimes != null) {
                for (LocalDateTime teachingTime : teachingTimes) {
                    if (isSameTime(examTime, teachingTime)) {
                        return true; // 发现冲突
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * 检测监考时间范围是否与教师上课时间冲突（考虑考试持续时间）
     * 
     * @param examSchedule 考试排期
     * @param teacherScheduleMap 教师上课时间表
     * @param examDurationMinutes 考试持续时间（分钟）
     * @return true=有冲突，false=无冲突
     */
    public boolean hasConflictWithDuration(ExamSchedule examSchedule, 
                                           Map<Long, List<LocalDateTime>> teacherScheduleMap,
                                           int examDurationMinutes) {
        if (examSchedule == null || examSchedule.getInvigilators() == null) {
            return false;
        }
        
        if (teacherScheduleMap == null || teacherScheduleMap.isEmpty()) {
            return false;
        }
        
        List<Long> invigilatorIds = parseInvigilatorIds(examSchedule.getInvigilators());
        if (invigilatorIds.isEmpty()) {
            return false;
        }
        
        LocalDateTime examStart = examSchedule.getExamDateTime();
        LocalDateTime examEnd = examStart.plusMinutes(examDurationMinutes);
        
        // 检查每个监考教师的上课时间是否与考试时间范围重叠
        for (Long teacherId : invigilatorIds) {
            List<LocalDateTime> teachingTimes = teacherScheduleMap.get(teacherId);
            if (teachingTimes != null) {
                for (LocalDateTime teachingTime : teachingTimes) {
                    // 假设上课时间也是2小时
                    LocalDateTime teachingEnd = teachingTime.plusHours(2);
                    
                    // 检查时间范围是否重叠
                    if (isTimeRangeOverlap(examStart, examEnd, teachingTime, teachingEnd)) {
                        return true; // 发现时间重叠
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * 获取冲突的教师列表
     * 
     * @param examSchedule 考试排期
     * @param teacherScheduleMap 教师上课时间表
     * @return 冲突的教师ID列表
     */
    public List<Long> getConflictingTeachers(ExamSchedule examSchedule, 
                                             Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        List<Long> conflictingTeachers = new ArrayList<>();
        
        if (examSchedule == null || examSchedule.getInvigilators() == null) {
            return conflictingTeachers;
        }
        
        if (teacherScheduleMap == null || teacherScheduleMap.isEmpty()) {
            return conflictingTeachers;
        }
        
        List<Long> invigilatorIds = parseInvigilatorIds(examSchedule.getInvigilators());
        LocalDateTime examTime = examSchedule.getExamDateTime();
        
        for (Long teacherId : invigilatorIds) {
            List<LocalDateTime> teachingTimes = teacherScheduleMap.get(teacherId);
            if (teachingTimes != null) {
                for (LocalDateTime teachingTime : teachingTimes) {
                    if (isSameTime(examTime, teachingTime)) {
                        conflictingTeachers.add(teacherId);
                        break; // 该教师已确认冲突，无需继续检查
                    }
                }
            }
        }
        
        return conflictingTeachers;
    }
    
    /**
     * 批量检测冲突
     * 
     * @param examSchedules 考试排期列表
     * @param teacherScheduleMap 教师上课时间表
     * @return Map<考试ID, 冲突教师ID列表>
     */
    public Map<Long, List<Long>> batchCheckConflict(List<ExamSchedule> examSchedules,
                                                     Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        Map<Long, List<Long>> conflicts = new HashMap<>();
        
        if (examSchedules == null || examSchedules.isEmpty()) {
            return conflicts;
        }
        
        for (ExamSchedule examSchedule : examSchedules) {
            List<Long> conflictingTeachers = getConflictingTeachers(examSchedule, teacherScheduleMap);
            if (!conflictingTeachers.isEmpty()) {
                conflicts.put(examSchedule.getExamId(), conflictingTeachers);
            }
        }
        
        return conflicts;
    }
    
    /**
     * 生成冲突报告
     * 
     * @param examSchedule 考试排期
     * @param teacherScheduleMap 教师上课时间表
     * @return 冲突报告字符串
     */
    public String generateConflictReport(ExamSchedule examSchedule,
                                         Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        List<Long> conflictingTeachers = getConflictingTeachers(examSchedule, teacherScheduleMap);
        
        if (conflictingTeachers.isEmpty()) {
            return "无监考冲突";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("考试ID: ").append(examSchedule.getExamId()).append("\n");
        report.append("考试时间: ").append(examSchedule.getExamDateTime()).append("\n");
        report.append("冲突教师: ");
        
        String teacherIds = conflictingTeachers.stream()
                .map(id -> "教师" + id)
                .collect(Collectors.joining(", "));
        report.append(teacherIds);
        
        return report.toString();
    }
    
    /**
     * 计算冲突严重程度
     * 
     * @param examSchedule 考试排期
     * @param teacherScheduleMap 教师上课时间表
     * @return 冲突教师数量（作为严重程度指标）
     */
    public int calculateConflictSeverity(ExamSchedule examSchedule,
                                         Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        List<Long> conflictingTeachers = getConflictingTeachers(examSchedule, teacherScheduleMap);
        return conflictingTeachers.size();
    }
    
    /**
     * 解析监考教师ID
     * 
     * @param invigilatorsStr 监考教师字符串（格式：[1,2,3] 或 "1,2,3"）
     * @return 教师ID列表
     */
    private List<Long> parseInvigilatorIds(String invigilatorsStr) {
        List<Long> ids = new ArrayList<>();
        
        if (invigilatorsStr == null || invigilatorsStr.trim().isEmpty()) {
            return ids;
        }
        
        // 移除方括号
        String cleaned = invigilatorsStr.replaceAll("[\\[\\]]", "").trim();
        
        if (cleaned.isEmpty()) {
            return ids;
        }
        
        // 分割并解析
        String[] parts = cleaned.split(",");
        for (String part : parts) {
            try {
                Long id = Long.parseLong(part.trim());
                ids.add(id);
            } catch (NumberFormatException e) {
                log.warn("无法解析监考教师ID: {}", part);
            }
        }
        
        return ids;
    }
    
    /**
     * 判断两个时间是否相同（精确到分钟）
     */
    private boolean isSameTime(LocalDateTime time1, LocalDateTime time2) {
        if (time1 == null || time2 == null) {
            return false;
        }
        
        return time1.getYear() == time2.getYear()
                && time1.getMonthValue() == time2.getMonthValue()
                && time1.getDayOfMonth() == time2.getDayOfMonth()
                && time1.getHour() == time2.getHour()
                && time1.getMinute() == time2.getMinute();
    }
    
    /**
     * 判断两个时间范围是否重叠
     */
    private boolean isTimeRangeOverlap(LocalDateTime start1, LocalDateTime end1,
                                       LocalDateTime start2, LocalDateTime end2) {
        // 时间范围重叠条件：start1 < end2 AND start2 < end1
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
