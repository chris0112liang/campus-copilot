package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.service.ClassroomService;
import com.smartcampus.edu.service.ScheduleConflictChecker;
import com.smartcampus.edu.service.SchedulingStrategyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 智能排课策略服务实现类
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 提供智能排课算法，根据课程特点自动推荐合适的时间和教室
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SchedulingStrategyServiceImpl implements SchedulingStrategyService {

    private final CourseMapper courseMapper;
    private final ClassroomService classroomService;
    private final ScheduleConflictChecker conflictChecker;

    /**
     * 智能推荐排课方案
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 推荐的排课方案列表（最多5个）
     */
    @Override
    public List<ScheduleRecommendation> recommendSchedules(Long courseId, String semester) {
        log.info("开始为课程【{}】智能推荐排课方案，学期：{}", courseId, semester);

        // 1. 获取课程信息
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }

        // 2. 查询可用教室（容量匹配）
        Integer requiredCapacity = course.getEnrolled() != null ? course.getEnrolled() : course.getCapacity();
        List<Classroom> availableClassrooms = classroomService.getAvailableClassrooms(
                requiredCapacity, null, null);

        if (availableClassrooms.isEmpty()) {
            throw new BusinessException("没有找到合适容量的可用教室");
        }

        // 按优先级和容量排序
        availableClassrooms.sort(Comparator
                .comparing(Classroom::getPriority, Comparator.reverseOrder())
                .thenComparing(Classroom::getCapacity));

        // 3. 生成候选时间段
        List<TimeSlot> candidateTimeSlots = generateCandidateTimeSlots();

        // 4. 遍历教室和时间段，找到无冲突的组合
        List<ScheduleRecommendation> recommendations = new ArrayList<>();

        for (Classroom classroom : availableClassrooms) {
            for (TimeSlot timeSlot : candidateTimeSlots) {
                // 创建临时排课对象用于冲突检测
                CourseSchedule tempSchedule = new CourseSchedule();
                tempSchedule.setCourseId(courseId);
                tempSchedule.setSemester(semester);
                tempSchedule.setClassroomId(classroom.getId());
                tempSchedule.setWeekDay(timeSlot.weekDay);
                tempSchedule.setStartWeek(1);
                tempSchedule.setEndWeek(18);
                tempSchedule.setStartTime(timeSlot.startTime);
                tempSchedule.setEndTime(timeSlot.endTime);

                // 检测冲突
                ScheduleConflictChecker.ConflictResult conflictResult =
                        conflictChecker.checkAllConflicts(tempSchedule);

                if (!conflictResult.hasConflict()) {
                    // 无冲突，添加到推荐列表
                    ScheduleRecommendation recommendation = new ScheduleRecommendation();
                    recommendation.setClassroom(classroom);
                    recommendation.setWeekDay(timeSlot.weekDay);
                    recommendation.setStartWeek(1);
                    recommendation.setEndWeek(18);
                    recommendation.setStartTime(timeSlot.startTime);
                    recommendation.setEndTime(timeSlot.endTime);
                    recommendation.setScore(calculateScore(classroom, timeSlot, course));
                    recommendation.setReason(generateReason(classroom, timeSlot, course));

                    recommendations.add(recommendation);

                    // 每个教室最多推荐1个时间段
                    break;
                }
            }

            // 找到5个推荐方案即可
            if (recommendations.size() >= 5) {
                break;
            }
        }

        // 按分数降序排序
        recommendations.sort(Comparator.comparing(ScheduleRecommendation::getScore, Comparator.reverseOrder()));

        log.info("为课程【{}】生成了{}个推荐方案", course.getCourseName(), recommendations.size());
        return recommendations;
    }

    /**
     * 生成候选时间段
     */
    private List<TimeSlot> generateCandidateTimeSlots() {
        List<TimeSlot> slots = new ArrayList<>();

        // 星期一到星期五
        for (int weekDay = 1; weekDay <= 5; weekDay++) {
            // 第1-2节 (08:00-09:40)
            slots.add(new TimeSlot(weekDay, LocalTime.of(8, 0), LocalTime.of(9, 40)));
            // 第3-4节 (10:00-11:40)
            slots.add(new TimeSlot(weekDay, LocalTime.of(10, 0), LocalTime.of(11, 40)));
            // 第5-6节 (14:00-15:40)
            slots.add(new TimeSlot(weekDay, LocalTime.of(14, 0), LocalTime.of(15, 40)));
            // 第7-8节 (16:00-17:40)
            slots.add(new TimeSlot(weekDay, LocalTime.of(16, 0), LocalTime.of(17, 40)));
        }

        return slots;
    }

    /**
     * 计算推荐分数
     */
    private Integer calculateScore(Classroom classroom, TimeSlot timeSlot, Course course) {
        int score = 100;

        // 教室优先级加分
        score += (classroom.getPriority() != null ? classroom.getPriority() : 5) * 10;

        // 教室容量匹配度（容量越接近越好）
        Integer requiredCapacity = course.getEnrolled() != null ? course.getEnrolled() : course.getCapacity();
        int capacityDiff = classroom.getCapacity() - requiredCapacity;
        if (capacityDiff < 10) {
            score += 30; // 容量非常匹配
        } else if (capacityDiff < 20) {
            score += 20; // 容量较匹配
        } else if (capacityDiff < 50) {
            score += 10; // 容量一般匹配
        }

        // 时间段偏好（上午时段加分）
        if (timeSlot.startTime.isBefore(LocalTime.of(12, 0))) {
            score += 20; // 上午时段
        } else {
            score += 10; // 下午时段
        }

        // 星期偏好（周一到周三加分）
        if (timeSlot.weekDay <= 3) {
            score += 15;
        } else if (timeSlot.weekDay <= 5) {
            score += 10;
        }

        return score;
    }

    /**
     * 生成推荐理由
     */
    private String generateReason(Classroom classroom, TimeSlot timeSlot, Course course) {
        StringBuilder reason = new StringBuilder();

        // 教室信息
        reason.append(String.format("教室【%s-%s】", classroom.getBuilding(), classroom.getName()));
        reason.append(String.format("（容量%d人）", classroom.getCapacity()));

        // 时间信息
        String[] weekDayNames = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        reason.append("，");
        reason.append(weekDayNames[timeSlot.weekDay]);
        reason.append(String.format(" %s-%s", timeSlot.startTime, timeSlot.endTime));

        // 优势说明
        if (classroom.getPriority() != null && classroom.getPriority() >= 8) {
            reason.append("，高优先级教室");
        }

        Integer requiredCapacity = course.getEnrolled() != null ? course.getEnrolled() : course.getCapacity();
        int capacityDiff = classroom.getCapacity() - requiredCapacity;
        if (capacityDiff < 10) {
            reason.append("，容量非常匹配");
        }

        return reason.toString();
    }

    /**
     * 时间段内部类
     */
    private static class TimeSlot {
        Integer weekDay;
        LocalTime startTime;
        LocalTime endTime;

        TimeSlot(Integer weekDay, LocalTime startTime, LocalTime endTime) {
            this.weekDay = weekDay;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    /**
     * 自动排课（选择最优方案）
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 自动生成的排课安排
     */
    @Override
    public CourseSchedule autoSchedule(Long courseId, String semester) {
        List<ScheduleRecommendation> recommendations = recommendSchedules(courseId, semester);

        if (recommendations.isEmpty()) {
            throw new BusinessException("无法找到合适的排课方案，请手动排课");
        }

        // 选择分数最高的方案
        ScheduleRecommendation best = recommendations.get(0);

        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourseId(courseId);
        schedule.setSemester(semester);
        schedule.setClassroomId(best.getClassroom().getId());
        schedule.setClassroom(best.getClassroom().getName());
        schedule.setBuilding(best.getClassroom().getBuilding());
        schedule.setWeekDay(best.getWeekDay());
        schedule.setStartWeek(best.getStartWeek());
        schedule.setEndWeek(best.getEndWeek());
        schedule.setStartTime(best.getStartTime());
        schedule.setEndTime(best.getEndTime());
        schedule.setRemark("智能排课推荐：" + best.getReason());

        log.info("为课程【{}】自动排课完成，推荐理由：{}", courseId, best.getReason());
        return schedule;
    }
}
