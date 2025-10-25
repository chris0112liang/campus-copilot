package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.CourseSchedule;

import java.time.LocalTime;
import java.util.List;

/**
 * 智能排课策略服务接口
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 提供智能排课算法，根据课程特点自动推荐合适的时间和教室
 */
public interface SchedulingStrategyService {

    /**
     * 排课推荐结果
     */
    class ScheduleRecommendation {
        private Classroom classroom;
        private Integer weekDay;
        private Integer startWeek;
        private Integer endWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private Integer score; // 推荐分数（越高越好）
        private String reason; // 推荐理由

        public Classroom getClassroom() {
            return classroom;
        }

        public void setClassroom(Classroom classroom) {
            this.classroom = classroom;
        }

        public Integer getWeekDay() {
            return weekDay;
        }

        public void setWeekDay(Integer weekDay) {
            this.weekDay = weekDay;
        }

        public Integer getStartWeek() {
            return startWeek;
        }

        public void setStartWeek(Integer startWeek) {
            this.startWeek = startWeek;
        }

        public Integer getEndWeek() {
            return endWeek;
        }

        public void setEndWeek(Integer endWeek) {
            this.endWeek = endWeek;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalTime startTime) {
            this.startTime = startTime;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalTime endTime) {
            this.endTime = endTime;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }

    /**
     * 智能推荐排课方案
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 推荐的排课方案列表（最多5个）
     */
    List<ScheduleRecommendation> recommendSchedules(Long courseId, String semester);

    /**
     * 自动排课（选择最优方案）
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 自动生成的排课安排
     */
    CourseSchedule autoSchedule(Long courseId, String semester);
}
