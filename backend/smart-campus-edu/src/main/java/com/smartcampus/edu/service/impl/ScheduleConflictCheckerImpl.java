package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.service.ScheduleConflictChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 排课冲突检测器实现类
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 负责检测各类排课冲突（教室冲突、教师冲突、学生冲突、容量冲突等）
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ScheduleConflictCheckerImpl implements ScheduleConflictChecker {

    private final CourseScheduleMapper scheduleMapper;
    private final CourseMapper courseMapper;
    private final ClassroomMapper classroomMapper;
    private final EnrollmentMapper enrollmentMapper;

    /**
     * 全面检测排课冲突
     *
     * @param schedule 待检测的课程安排
     * @return 冲突检测结果
     */
    @Override
    public ConflictResult checkAllConflicts(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        // 1. 时间有效性检查
        conflicts.addAll(checkTimeValidity(schedule));

        // 2. 教室冲突检测
        if (schedule.getClassroomId() != null) {
            conflicts.addAll(checkClassroomConflict(schedule));
        }

        // 3. 教师冲突检测
        conflicts.addAll(checkTeacherConflict(schedule));

        // 4. 学生冲突检测
        conflicts.addAll(checkStudentConflict(schedule));

        // 5. 教室容量检测
        if (schedule.getClassroomId() != null) {
            conflicts.addAll(checkClassroomCapacity(schedule));
        }

        return new ConflictResult(!conflicts.isEmpty(), conflicts);
    }

    /**
     * 检查时间有效性
     */
    private List<String> checkTimeValidity(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        // 检查周次范围
        if (schedule.getStartWeek() == null || schedule.getEndWeek() == null) {
            conflicts.add("开始周次和结束周次不能为空");
        } else {
            if (schedule.getStartWeek() < 1 || schedule.getStartWeek() > 20) {
                conflicts.add("开始周次必须在1-20周之间");
            }
            if (schedule.getEndWeek() < 1 || schedule.getEndWeek() > 20) {
                conflicts.add("结束周次必须在1-20周之间");
            }
            if (schedule.getStartWeek() > schedule.getEndWeek()) {
                conflicts.add("开始周次不能大于结束周次");
            }
        }

        // 检查星期范围
        if (schedule.getWeekDay() == null || schedule.getWeekDay() < 1 || schedule.getWeekDay() > 7) {
            conflicts.add("星期必须在1-7之间（1=周一，7=周日）");
        }

        // 检查时间范围
        if (schedule.getStartTime() == null || schedule.getEndTime() == null) {
            conflicts.add("开始时间和结束时间不能为空");
        } else if (!schedule.getStartTime().isBefore(schedule.getEndTime())) {
            conflicts.add("开始时间必须早于结束时间");
        }

        return conflicts;
    }

    /**
     * 检查教室冲突
     */
    private List<String> checkClassroomConflict(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        LambdaQueryWrapper<CourseSchedule> query = new LambdaQueryWrapper<>();
        query.eq(CourseSchedule::getClassroomId, schedule.getClassroomId())
                .eq(CourseSchedule::getSemester, schedule.getSemester())
                .eq(CourseSchedule::getWeekDay, schedule.getWeekDay());

        // 排除自己（更新时）
        if (schedule.getId() != null) {
            query.ne(CourseSchedule::getId, schedule.getId());
        }

        List<CourseSchedule> existingSchedules = scheduleMapper.selectList(query);

        for (CourseSchedule existing : existingSchedules) {
            // 检查周次是否重叠
            if (isWeekOverlap(schedule.getStartWeek(), schedule.getEndWeek(),
                    existing.getStartWeek(), existing.getEndWeek())) {
                // 检查时间是否重叠
                if (isTimeOverlap(schedule.getStartTime(), schedule.getEndTime(),
                        existing.getStartTime(), existing.getEndTime())) {
                    Course course = courseMapper.selectById(existing.getCourseId());
                    conflicts.add(String.format("教室冲突：该时间段教室已被课程【%s】占用",
                            course != null ? course.getCourseName() : "未知课程"));
                }
            }
        }

        return conflicts;
    }

    /**
     * 检查教师冲突
     */
    private List<String> checkTeacherConflict(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        // 查询当前课程的教师
        Course currentCourse = courseMapper.selectById(schedule.getCourseId());
        if (currentCourse == null || currentCourse.getTeacherId() == null) {
            return conflicts;
        }

        Long teacherId = currentCourse.getTeacherId();

        // 查询该教师在同一时间段的其他课程
        LambdaQueryWrapper<Course> courseQuery = new LambdaQueryWrapper<>();
        courseQuery.eq(Course::getTeacherId, teacherId)
                .eq(Course::getSemester, schedule.getSemester())
                .ne(Course::getId, schedule.getCourseId());

        List<Course> teacherCourses = courseMapper.selectList(courseQuery);

        for (Course course : teacherCourses) {
            LambdaQueryWrapper<CourseSchedule> scheduleQuery = new LambdaQueryWrapper<>();
            scheduleQuery.eq(CourseSchedule::getCourseId, course.getId())
                    .eq(CourseSchedule::getWeekDay, schedule.getWeekDay());

            List<CourseSchedule> courseSchedules = scheduleMapper.selectList(scheduleQuery);

            for (CourseSchedule existing : courseSchedules) {
                if (isWeekOverlap(schedule.getStartWeek(), schedule.getEndWeek(),
                        existing.getStartWeek(), existing.getEndWeek())) {
                    if (isTimeOverlap(schedule.getStartTime(), schedule.getEndTime(),
                            existing.getStartTime(), existing.getEndTime())) {
                        conflicts.add(String.format("教师冲突：该时间段教师需要授课【%s】课程",
                                course.getCourseName()));
                    }
                }
            }
        }

        return conflicts;
    }

    /**
     * 检查学生冲突
     */
    private List<String> checkStudentConflict(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        // 查询已选该课程的学生
        LambdaQueryWrapper<Enrollment> enrollQuery = new LambdaQueryWrapper<>();
        enrollQuery.eq(Enrollment::getCourseId, schedule.getCourseId())
                .eq(Enrollment::getStatus, 1); // 已选课状态

        List<Enrollment> enrollments = enrollmentMapper.selectList(enrollQuery);

        if (enrollments.isEmpty()) {
            return conflicts; // 无学生选课，无冲突
        }

        int conflictStudentCount = 0;

        // 检查每个学生是否有时间冲突
        for (Enrollment enrollment : enrollments) {
            Long studentId = enrollment.getStudentId();

            // 查询该学生的其他选课
            LambdaQueryWrapper<Enrollment> otherEnrollQuery = new LambdaQueryWrapper<>();
            otherEnrollQuery.eq(Enrollment::getStudentId, studentId)
                    .eq(Enrollment::getStatus, 1)
                    .ne(Enrollment::getCourseId, schedule.getCourseId());

            List<Enrollment> otherEnrollments = enrollmentMapper.selectList(otherEnrollQuery);

            for (Enrollment otherEnroll : otherEnrollments) {
                // 查询其他课程的时间安排
                LambdaQueryWrapper<CourseSchedule> otherScheduleQuery = new LambdaQueryWrapper<>();
                otherScheduleQuery.eq(CourseSchedule::getCourseId, otherEnroll.getCourseId())
                        .eq(CourseSchedule::getWeekDay, schedule.getWeekDay());

                List<CourseSchedule> otherSchedules = scheduleMapper.selectList(otherScheduleQuery);

                for (CourseSchedule otherSchedule : otherSchedules) {
                    if (isWeekOverlap(schedule.getStartWeek(), schedule.getEndWeek(),
                            otherSchedule.getStartWeek(), otherSchedule.getEndWeek())) {
                        if (isTimeOverlap(schedule.getStartTime(), schedule.getEndTime(),
                                otherSchedule.getStartTime(), otherSchedule.getEndTime())) {
                            conflictStudentCount++;
                            break; // 该学生已检测到冲突，跳出内层循环
                        }
                    }
                }
            }
        }

        if (conflictStudentCount > 0) {
            conflicts.add(String.format("学生冲突：有%d名学生在该时间段有其他课程", conflictStudentCount));
        }

        return conflicts;
    }

    /**
     * 检查教室容量
     */
    private List<String> checkClassroomCapacity(CourseSchedule schedule) {
        List<String> conflicts = new ArrayList<>();

        Course course = courseMapper.selectById(schedule.getCourseId());
        if (course == null) {
            return conflicts;
        }

        Classroom classroom = classroomMapper.selectById(schedule.getClassroomId());
        if (classroom == null) {
            conflicts.add("教室不存在");
            return conflicts;
        }

        if (course.getEnrolled() != null && course.getEnrolled() > classroom.getCapacity()) {
            conflicts.add(String.format("教室容量不足：已选课%d人，教室容量%d人",
                    course.getEnrolled(), classroom.getCapacity()));
        }

        return conflicts;
    }

    /**
     * 判断周次是否重叠
     */
    private boolean isWeekOverlap(Integer start1, Integer end1, Integer start2, Integer end2) {
        return !(end1 < start2 || end2 < start1);
    }

    /**
     * 判断时间是否重叠
     */
    private boolean isTimeOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return !(end1.isBefore(start2) || end1.equals(start2) || end2.isBefore(start1) || end2.equals(start1));
    }

    /**
     * 检测并抛出异常（如有冲突）
     */
    @Override
    public void checkAndThrow(CourseSchedule schedule) {
        ConflictResult result = checkAllConflicts(schedule);
        if (result.hasConflict()) {
            throw new BusinessException("排课冲突：" + String.join("；", result.getConflictMessages()));
        }
    }
}
