package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.service.EnrollmentConflictDetectionService;
import com.smartcampus.edu.vo.EnrollmentConflictResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 选课冲突检测服务实现
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 1: 选课冲突检测增强 - TDD实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentConflictDetectionServiceImpl implements EnrollmentConflictDetectionService {

    private final CourseMapper courseMapper;
    private final CourseScheduleMapper courseScheduleMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ScoreMapper scoreMapper;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public EnrollmentConflictResult checkTimeConflict(Long studentId, Long courseId, String semester) {
        log.debug("检测时间冲突，学生ID: {}, 课程ID: {}, 学期: {}", studentId, courseId, semester);

        // 1. 查询待选课程的上课时间
        List<CourseSchedule> targetSchedules = courseScheduleMapper.selectByCourseId(courseId);
        if (CollectionUtils.isEmpty(targetSchedules)) {
            // 没有设置上课时间，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 2. 查询学生已选课程的所有上课时间
        List<CourseSchedule> existingSchedules = courseScheduleMapper.selectStudentSchedule(studentId, semester);
        if (CollectionUtils.isEmpty(existingSchedules)) {
            // 学生还没有选课，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 3. 遍历检测时间冲突
        for (CourseSchedule targetSchedule : targetSchedules) {
            for (CourseSchedule existingSchedule : existingSchedules) {
                if (isTimeConflict(targetSchedule, existingSchedule)) {
                    // 查询冲突课程名称
                    Course conflictCourse = courseMapper.selectById(existingSchedule.getCourseId());
                    String conflictCourseName = conflictCourse != null ? conflictCourse.getCourseName() : "未知课程";

                    String conflictMessage = String.format(
                            "该课程与已选课程《%s》上课时间冲突（周%d %s-%s）",
                            conflictCourseName,
                            existingSchedule.getWeekDay(),
                            existingSchedule.getStartTime().format(TIME_FORMATTER),
                            existingSchedule.getEndTime().format(TIME_FORMATTER));

                    EnrollmentConflictResult result = EnrollmentConflictResult.conflict(
                            "TIME_CONFLICT",
                            conflictMessage,
                            existingSchedule.getCourseId(),
                            conflictCourseName);

                    // 添加详细信息
                    result.addDetail(EnrollmentConflictResult.ConflictDetail.builder()
                            .detailType("time_conflict_detail")
                            .weekDay(existingSchedule.getWeekDay())
                            .startWeek(existingSchedule.getStartWeek())
                            .endWeek(existingSchedule.getEndWeek())
                            .startTime(existingSchedule.getStartTime().format(TIME_FORMATTER))
                            .endTime(existingSchedule.getEndTime().format(TIME_FORMATTER))
                            .relatedCourseId(existingSchedule.getCourseId())
                            .relatedCourseName(conflictCourseName)
                            .build());

                    log.warn("检测到时间冲突: {}", conflictMessage);
                    return result;
                }
            }
        }

        log.debug("时间冲突检测通过");
        return EnrollmentConflictResult.noConflict();
    }

    @Override
    public EnrollmentConflictResult checkCapacityLimit(Long courseId) {
        log.debug("检测容量限制，课程ID: {}", courseId);

        // 查询课程信息
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            return EnrollmentConflictResult.conflict("COURSE_NOT_FOUND", "课程不存在");
        }

        // 检查容量
        Integer capacity = course.getCapacity();
        Integer enrolled = course.getEnrolled();

        if (capacity == null || enrolled == null) {
            // 没有设置容量限制，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        if (enrolled >= capacity) {
            String conflictMessage = String.format(
                    "课程《%s》容量已满（容量: %d，已选: %d）",
                    course.getCourseName(), capacity, enrolled);
            log.warn("检测到容量已满: {}", conflictMessage);
            return EnrollmentConflictResult.conflict("CAPACITY_FULL", conflictMessage);
        }

        log.debug("容量检测通过，课程: {}, 剩余名额: {}", course.getCourseName(), capacity - enrolled);
        return EnrollmentConflictResult.noConflict();
    }

    @Override
    public EnrollmentConflictResult checkPrerequisites(Long studentId, 
                                                      List<Long> prerequisiteCourseIds, 
                                                      Integer logic) {
        log.debug("检测前置课程，学生ID: {}, 前置课程: {}, 逻辑: {}", studentId, prerequisiteCourseIds, logic);

        if (CollectionUtils.isEmpty(prerequisiteCourseIds)) {
            // 没有前置课程要求，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 查询学生已通过的课程成绩（总分>=60）
        LambdaQueryWrapper<Score> scoreQuery = new LambdaQueryWrapper<>();
        scoreQuery.eq(Score::getStudentId, studentId)
                .in(Score::getCourseId, prerequisiteCourseIds)
                .ge(Score::getTotalScore, 60)
                .eq(Score::getStatus, 1); // 已发布的成绩
        List<Score> passedScores = scoreMapper.selectList(scoreQuery);

        List<Long> passedCourseIds = passedScores.stream()
                .map(Score::getCourseId)
                .collect(Collectors.toList());

        // 根据前置逻辑判断
        Integer prerequisiteLogic = logic != null ? logic : 0;

        if (prerequisiteLogic == 0) {
            // 全部通过逻辑（AND）
            List<Long> notPassedIds = prerequisiteCourseIds.stream()
                    .filter(id -> !passedCourseIds.contains(id))
                    .collect(Collectors.toList());

            if (!notPassedIds.isEmpty()) {
                // 查询未通过课程的名称
                List<Course> notPassedCourses = courseMapper.selectBatchIds(notPassedIds);
                String courseNames = notPassedCourses.stream()
                        .map(Course::getCourseName)
                        .collect(Collectors.joining("、"));

                String conflictMessage = String.format("需要先完成前置课程：%s", courseNames);
                log.warn("检测到前置课程未完成: {}", conflictMessage);
                return EnrollmentConflictResult.conflict("PREREQUISITE_NOT_COMPLETED", conflictMessage);
            }
        } else {
            // 任意通过逻辑（OR）
            boolean hasAnyPassed = prerequisiteCourseIds.stream()
                    .anyMatch(passedCourseIds::contains);

            if (!hasAnyPassed) {
                // 查询所有前置课程名称
                List<Course> prerequisiteCourses = courseMapper.selectBatchIds(prerequisiteCourseIds);
                String courseNames = prerequisiteCourses.stream()
                        .map(Course::getCourseName)
                        .collect(Collectors.joining("、"));

                String conflictMessage = String.format("需要先完成以下任意一门课程：%s", courseNames);
                log.warn("检测到前置课程未完成: {}", conflictMessage);
                return EnrollmentConflictResult.conflict("PREREQUISITE_NOT_COMPLETED", conflictMessage);
            }
        }

        log.debug("前置课程检测通过");
        return EnrollmentConflictResult.noConflict();
    }

    @Override
    public EnrollmentConflictResult checkMutualExclusion(Long studentId, 
                                                         List<Long> excludeCourseIds, 
                                                         String semester) {
        log.debug("检测互斥课程，学生ID: {}, 互斥课程: {}, 学期: {}", studentId, excludeCourseIds, semester);

        if (CollectionUtils.isEmpty(excludeCourseIds)) {
            // 没有互斥课程，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 查询学生本学期已选的互斥课程
        LambdaQueryWrapper<Enrollment> enrollQuery = new LambdaQueryWrapper<>();
        enrollQuery.eq(Enrollment::getStudentId, studentId)
                .eq(Enrollment::getSemester, semester)
                .in(Enrollment::getCourseId, excludeCourseIds)
                .in(Enrollment::getStatus, 0, 1); // 待审核或已选中
        List<Enrollment> conflictEnrollments = enrollmentMapper.selectList(enrollQuery);

        if (!CollectionUtils.isEmpty(conflictEnrollments)) {
            // 查询冲突课程名称
            Long conflictCourseId = conflictEnrollments.get(0).getCourseId();
            Course conflictCourse = courseMapper.selectById(conflictCourseId);
            String conflictCourseName = conflictCourse != null ? conflictCourse.getCourseName() : "未知课程";

            String conflictMessage = String.format(
                    "该课程与已选课程《%s》互斥，不能同时选修",
                    conflictCourseName);

            log.warn("检测到互斥课程冲突: {}", conflictMessage);
            return EnrollmentConflictResult.conflict(
                    "MUTUAL_EXCLUSION",
                    conflictMessage,
                    conflictCourseId,
                    conflictCourseName);
        }

        log.debug("互斥课程检测通过");
        return EnrollmentConflictResult.noConflict();
    }

    @Override
    public EnrollmentConflictResult checkSameTeacher(Long studentId, Long courseId, String semester) {
        log.debug("检测同教师课程冲突，学生ID: {}, 课程ID: {}, 学期: {}", studentId, courseId, semester);

        // 1. 查询待选课程的教师ID
        Course targetCourse = courseMapper.selectById(courseId);
        if (targetCourse == null || targetCourse.getTeacherId() == null) {
            // 课程不存在或没有教师，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        Long teacherId = targetCourse.getTeacherId();

        // 2. 查询待选课程的上课时间
        List<CourseSchedule> targetSchedules = courseScheduleMapper.selectByCourseId(courseId);
        if (CollectionUtils.isEmpty(targetSchedules)) {
            // 没有设置上课时间，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 3. 查询该教师本学期其他课程的上课时间
        List<CourseSchedule> teacherSchedules = courseScheduleMapper
                .selectByTeacherAndSemester(teacherId, semester);
        if (CollectionUtils.isEmpty(teacherSchedules)) {
            // 教师没有其他课程，无冲突
            return EnrollmentConflictResult.noConflict();
        }

        // 4. 过滤掉当前课程
        teacherSchedules = teacherSchedules.stream()
                .filter(schedule -> !courseId.equals(schedule.getCourseId()))
                .collect(Collectors.toList());

        // 5. 检测时间冲突
        for (CourseSchedule targetSchedule : targetSchedules) {
            for (CourseSchedule teacherSchedule : teacherSchedules) {
                if (isTimeConflict(targetSchedule, teacherSchedule)) {
                    // 查询冲突课程名称
                    Course conflictCourse = courseMapper.selectById(teacherSchedule.getCourseId());
                    String conflictCourseName = conflictCourse != null ? conflictCourse.getCourseName() : "未知课程";

                    String conflictMessage = String.format(
                            "该课程与同教师的其他课程《%s》上课时间冲突（周%d %s-%s）",
                            conflictCourseName,
                            teacherSchedule.getWeekDay(),
                            teacherSchedule.getStartTime().format(TIME_FORMATTER),
                            teacherSchedule.getEndTime().format(TIME_FORMATTER));

                    log.warn("检测到同教师课程时间冲突: {}", conflictMessage);
                    return EnrollmentConflictResult.conflict(
                            "SAME_TEACHER_CONFLICT",
                            conflictMessage,
                            teacherSchedule.getCourseId(),
                            conflictCourseName);
                }
            }
        }

        log.debug("同教师课程检测通过");
        return EnrollmentConflictResult.noConflict();
    }

    @Override
    public EnrollmentConflictResult checkAllConflicts(Long studentId, Long courseId, String semester) {
        log.info("执行综合冲突检测，学生ID: {}, 课程ID: {}, 学期: {}", studentId, courseId, semester);

        // 1. 容量限制检测
        EnrollmentConflictResult result = checkCapacityLimit(courseId);
        if (result.getHasConflict()) {
            return result;
        }

        // 2. 时间冲突检测
        result = checkTimeConflict(studentId, courseId, semester);
        if (result.getHasConflict()) {
            return result;
        }

        // 3. 同教师课程检测
        result = checkSameTeacher(studentId, courseId, semester);
        if (result.getHasConflict()) {
            return result;
        }

        // 注意：前置课程检测和互斥课程检测需要额外的参数
        // 这两个检测通常由EnrollmentValidationService调用
        // 如果需要在这里调用，需要先查询课程开设规则

        log.info("综合冲突检测全部通过");
        return EnrollmentConflictResult.noConflict();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 判断两个时间段是否冲突
     *
     * @param schedule1 时间段1
     * @param schedule2 时间段2
     * @return true-冲突，false-不冲突
     */
    private boolean isTimeConflict(CourseSchedule schedule1, CourseSchedule schedule2) {
        // 1. 检查星期几是否相同
        if (!schedule1.getWeekDay().equals(schedule2.getWeekDay())) {
            return false;
        }

        // 2. 检查周次是否重叠
        if (!isWeekOverlap(schedule1.getStartWeek(), schedule1.getEndWeek(),
                schedule2.getStartWeek(), schedule2.getEndWeek())) {
            return false;
        }

        // 3. 检查时间段是否重叠
        return isTimeOverlap(schedule1.getStartTime(), schedule1.getEndTime(),
                schedule2.getStartTime(), schedule2.getEndTime());
    }

    /**
     * 判断两个周次范围是否重叠
     * 
     * <p>重叠条件：start1 <= end2 AND start2 <= end1
     *
     * @param start1 周次范围1的开始周次
     * @param end1   周次范围1的结束周次
     * @param start2 周次范围2的开始周次
     * @param end2   周次范围2的结束周次
     * @return true-重叠，false-不重叠
     */
    private boolean isWeekOverlap(int start1, int end1, int start2, int end2) {
        return start1 <= end2 && start2 <= end1;
    }

    /**
     * 判断两个时间段是否重叠
     * 
     * <p>重叠条件：start1 < end2 AND start2 < end1
     *
     * @param start1 时间段1的开始时间
     * @param end1   时间段1的结束时间
     * @param start2 时间段2的开始时间
     * @param end2   时间段2的结束时间
     * @return true-重叠，false-不重叠
     */
    private boolean isTimeOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
