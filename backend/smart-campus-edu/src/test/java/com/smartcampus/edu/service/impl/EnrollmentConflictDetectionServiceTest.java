package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.vo.EnrollmentConflictResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 选课冲突检测服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description TDD测试驱动开发 - Phase 1: 选课冲突检测增强
 */
@DisplayName("选课冲突检测服务测试")
class EnrollmentConflictDetectionServiceTest extends BaseTest {

    @Mock
    private CourseMapper courseMapper;

    @Mock
    private CourseScheduleMapper courseScheduleMapper;

    @Mock
    private EnrollmentMapper enrollmentMapper;

    @Mock
    private ScoreMapper scoreMapper;

    @InjectMocks
    private EnrollmentConflictDetectionServiceImpl conflictDetectionService;

    private Long studentId;
    private Long courseId;
    private String semester;

    @BeforeEach
    public void setUp() {
        super.setUp();
        studentId = 1001L;
        courseId = 2001L;
        semester = "2025-1";
    }

    // ==================== 时间冲突检测测试（5个） ====================

    @Test
    @DisplayName("01. 时间冲突检测 - 完全重叠（同一时间段）")
    void testTimeConflict_CompleteOverlap() {
        // 准备待选课程的上课时间（周一 08:00-09:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 1, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备已选课程的上课时间（周一 08:00-09:40）
        CourseSchedule existingSchedule = createSchedule(3001L, 1, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // Mock数据
        when(courseScheduleMapper.selectByCourseId(eq(courseId)))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectStudentSchedule(eq(studentId), eq(semester)))
                .thenReturn(Collections.singletonList(existingSchedule));

        Course conflictCourse = new Course();
        conflictCourse.setId(3001L);
        conflictCourse.setCourseName("高等数学");
        when(courseMapper.selectById(eq(3001L))).thenReturn(conflictCourse);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkTimeConflict(studentId, courseId, semester);

        // 断言：有冲突
        assertTrue(result.getHasConflict(), "应该检测到时间冲突");
        assertEquals("TIME_CONFLICT", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("高等数学"));
        assertTrue(result.getConflictMessage().contains("周"));
        assertTrue(result.getConflictMessage().contains("08:00-09:40"));
    }

    @Test
    @DisplayName("02. 时间冲突检测 - 部分重叠（时间段交叉）")
    void testTimeConflict_PartialOverlap() {
        // 准备待选课程的上课时间（周二 10:00-11:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 2, 1, 18, 
                LocalTime.of(10, 0), LocalTime.of(11, 40));

        // 准备已选课程的上课时间（周二 11:00-12:40，有40分钟重叠）
        CourseSchedule existingSchedule = createSchedule(3002L, 2, 1, 18, 
                LocalTime.of(11, 0), LocalTime.of(12, 40));

        // Mock数据
        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectStudentSchedule(studentId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        Course conflictCourse = new Course();
        conflictCourse.setId(3002L);
        conflictCourse.setCourseName("线性代数");
        when(courseMapper.selectById(3002L)).thenReturn(conflictCourse);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkTimeConflict(studentId, courseId, semester);

        // 断言：有冲突
        assertTrue(result.getHasConflict(), "应该检测到部分时间重叠");
        assertEquals("TIME_CONFLICT", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("线性代数"));
    }

    @Test
    @DisplayName("03. 时间冲突检测 - 无冲突（不同星期）")
    void testTimeConflict_DifferentDay() {
        // 准备待选课程的上课时间（周三 08:00-09:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 3, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备已选课程的上课时间（周四 08:00-09:40，不同星期）
        CourseSchedule existingSchedule = createSchedule(3003L, 4, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // Mock数据
        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectStudentSchedule(studentId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkTimeConflict(studentId, courseId, semester);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "不同星期不应该有冲突");
    }

    @Test
    @DisplayName("04. 时间冲突检测 - 无冲突（周次不重叠）")
    void testTimeConflict_DifferentWeeks() {
        // 准备待选课程的上课时间（周一 08:00-09:40，第1-8周）
        CourseSchedule targetSchedule = createSchedule(courseId, 1, 1, 8, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备已选课程的上课时间（周一 08:00-09:40，第9-18周，周次不重叠）
        CourseSchedule existingSchedule = createSchedule(3004L, 1, 9, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // Mock数据
        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectStudentSchedule(studentId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkTimeConflict(studentId, courseId, semester);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "周次不重叠不应该有冲突");
    }

    @Test
    @DisplayName("05. 时间冲突检测 - 无冲突（时间段不重叠，有课间休息）")
    void testTimeConflict_AdjacentTime() {
        // 准备待选课程的上课时间（周五 08:00-09:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 5, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备已选课程的上课时间（周五 10:00-11:40，有20分钟课间休息）
        CourseSchedule existingSchedule = createSchedule(3005L, 5, 1, 18, 
                LocalTime.of(10, 0), LocalTime.of(11, 40));

        // Mock数据
        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectStudentSchedule(studentId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkTimeConflict(studentId, courseId, semester);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "相邻时间段不应该有冲突");
    }

    // ==================== 容量限制检测测试（3个） ====================

    @Test
    @DisplayName("06. 容量限制检测 - 容量已满（enrolled = capacity）")
    void testCapacityLimit_Full() {
        // 准备课程信息（容量100，已选100）
        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("计算机网络");
        course.setCapacity(100);
        course.setEnrolled(100);

        when(courseMapper.selectById(courseId)).thenReturn(course);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkCapacityLimit(courseId);

        // 断言：容量已满
        assertTrue(result.getHasConflict(), "应该检测到容量已满");
        assertEquals("CAPACITY_FULL", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("容量已满"));
    }

    @Test
    @DisplayName("07. 容量限制检测 - 容量充足（enrolled < capacity）")
    void testCapacityLimit_Available() {
        // 准备课程信息（容量100，已选60）
        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("数据结构");
        course.setCapacity(100);
        course.setEnrolled(60);

        when(courseMapper.selectById(courseId)).thenReturn(course);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkCapacityLimit(courseId);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "容量充足不应该有冲突");
    }

    @Test
    @DisplayName("08. 容量限制检测 - 边界条件（还剩1个名额）")
    void testCapacityLimit_OnlyOne() {
        // 准备课程信息（容量100，已选99）
        Course course = new Course();
        course.setId(courseId);
        course.setCourseName("操作系统");
        course.setCapacity(100);
        course.setEnrolled(99);

        when(courseMapper.selectById(courseId)).thenReturn(course);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkCapacityLimit(courseId);

        // 断言：无冲突（还有1个名额）
        assertFalse(result.getHasConflict(), "还有1个名额应该可以选课");
    }

    // ==================== 前置课程检测测试（3个） ====================

    @Test
    @DisplayName("09. 前置课程检测 - 未完成前置课程（全部通过逻辑）")
    void testPrerequisite_NotCompleted_AllRequired() {
        // 准备前置课程列表（需要全部通过）
        List<Long> prerequisiteCourseIds = Arrays.asList(4001L, 4002L);

        // Mock学生成绩：只通过了1门，另1门未通过
        Score passedScore = new Score();
        passedScore.setCourseId(4001L);
        passedScore.setTotalScore(new BigDecimal("75.0"));
        passedScore.setStatus(1);

        when(scoreMapper.selectList(any())).thenReturn(Collections.singletonList(passedScore));

        // Mock课程信息
        Course prerequisiteCourse = new Course();
        prerequisiteCourse.setId(4002L);
        prerequisiteCourse.setCourseName("高等数学A");
        when(courseMapper.selectBatchIds(anyList()))
                .thenReturn(Collections.singletonList(prerequisiteCourse));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkPrerequisites(studentId, prerequisiteCourseIds, 0); // 0=全部通过

        // 断言：有冲突
        assertTrue(result.getHasConflict(), "应该检测到前置课程未完成");
        assertEquals("PREREQUISITE_NOT_COMPLETED", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("高等数学A"));
    }

    @Test
    @DisplayName("10. 前置课程检测 - 已完成前置课程（全部通过）")
    void testPrerequisite_Completed_AllRequired() {
        // 准备前置课程列表
        List<Long> prerequisiteCourseIds = Arrays.asList(4001L, 4002L);

        // Mock学生成绩：全部通过
        Score score1 = new Score();
        score1.setCourseId(4001L);
        score1.setTotalScore(new BigDecimal("75.0"));
        score1.setStatus(1);

        Score score2 = new Score();
        score2.setCourseId(4002L);
        score2.setTotalScore(new BigDecimal("80.0"));
        score2.setStatus(1);

        when(scoreMapper.selectList(any())).thenReturn(Arrays.asList(score1, score2));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkPrerequisites(studentId, prerequisiteCourseIds, 0); // 0=全部通过

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "所有前置课程已完成，不应该有冲突");
    }

    @Test
    @DisplayName("11. 前置课程检测 - 任意通过逻辑（至少完成1门）")
    void testPrerequisite_AnyPassed() {
        // 准备前置课程列表
        List<Long> prerequisiteCourseIds = Arrays.asList(4001L, 4002L, 4003L);

        // Mock学生成绩：只通过了1门
        Score passedScore = new Score();
        passedScore.setCourseId(4002L);
        passedScore.setTotalScore(new BigDecimal("75.0"));
        passedScore.setStatus(1);

        when(scoreMapper.selectList(any())).thenReturn(Collections.singletonList(passedScore));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkPrerequisites(studentId, prerequisiteCourseIds, 1); // 1=任意通过

        // 断言：无冲突（至少完成1门即可）
        assertFalse(result.getHasConflict(), "任意通过逻辑，完成1门即可，不应该有冲突");
    }

    // ==================== 互斥课程检测测试（2个） ====================

    @Test
    @DisplayName("12. 互斥课程检测 - 已选互斥课程")
    void testMutualExclusion_HasConflict() {
        // 准备互斥课程列表
        List<Long> excludeCourseIds = Arrays.asList(5001L, 5002L);

        // Mock学生已选课程：已选了互斥课程5001
        Enrollment enrollment = new Enrollment();
        enrollment.setCourseId(5001L);
        enrollment.setStatus(1); // 已选中

        when(enrollmentMapper.selectList(any()))
                .thenReturn(Collections.singletonList(enrollment));

        // Mock课程信息
        Course conflictCourse = new Course();
        conflictCourse.setId(5001L);
        conflictCourse.setCourseName("C语言程序设计");
        when(courseMapper.selectById(5001L)).thenReturn(conflictCourse);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkMutualExclusion(studentId, excludeCourseIds, semester);

        // 断言：有冲突
        assertTrue(result.getHasConflict(), "应该检测到互斥课程冲突");
        assertEquals("MUTUAL_EXCLUSION", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("C语言程序设计"));
    }

    @Test
    @DisplayName("13. 互斥课程检测 - 未选互斥课程")
    void testMutualExclusion_NoConflict() {
        // 准备互斥课程列表
        List<Long> excludeCourseIds = Arrays.asList(5001L, 5002L);

        // Mock学生已选课程：未选互斥课程
        when(enrollmentMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkMutualExclusion(studentId, excludeCourseIds, semester);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "未选互斥课程，不应该有冲突");
    }

    // ==================== 同教师课程检测测试（2个） ====================

    @Test
    @DisplayName("14. 同教师课程检测 - 已选同教师其他课程且时间冲突")
    void testSameTeacher_TimeConflict() {
        Long teacherId = 6001L;

        // 准备待选课程的上课时间（周一 08:00-09:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 1, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备同教师其他课程的上课时间（周一 08:00-09:40，冲突）
        CourseSchedule existingSchedule = createSchedule(7001L, 1, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // Mock数据
        Course targetCourse = new Course();
        targetCourse.setId(courseId);
        targetCourse.setTeacherId(teacherId);
        when(courseMapper.selectById(courseId)).thenReturn(targetCourse);

        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectByTeacherAndSemester(teacherId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        Course existingCourse = new Course();
        existingCourse.setId(7001L);
        existingCourse.setCourseName("Java程序设计");
        when(courseMapper.selectById(7001L)).thenReturn(existingCourse);

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkSameTeacher(studentId, courseId, semester);

        // 断言：有冲突
        assertTrue(result.getHasConflict(), "应该检测到同教师课程时间冲突");
        assertEquals("SAME_TEACHER_CONFLICT", result.getConflictType());
        assertTrue(result.getConflictMessage().contains("Java程序设计"));
    }

    @Test
    @DisplayName("15. 同教师课程检测 - 同教师但时间不冲突")
    void testSameTeacher_NoTimeConflict() {
        Long teacherId = 6001L;

        // 准备待选课程的上课时间（周一 08:00-09:40）
        CourseSchedule targetSchedule = createSchedule(courseId, 1, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // 准备同教师其他课程的上课时间（周二 08:00-09:40，不冲突）
        CourseSchedule existingSchedule = createSchedule(7002L, 2, 1, 18, 
                LocalTime.of(8, 0), LocalTime.of(9, 40));

        // Mock数据
        Course targetCourse = new Course();
        targetCourse.setId(courseId);
        targetCourse.setTeacherId(teacherId);
        when(courseMapper.selectById(courseId)).thenReturn(targetCourse);

        when(courseScheduleMapper.selectByCourseId(courseId))
                .thenReturn(Collections.singletonList(targetSchedule));
        when(courseScheduleMapper.selectByTeacherAndSemester(teacherId, semester))
                .thenReturn(Collections.singletonList(existingSchedule));

        // 执行检测
        EnrollmentConflictResult result = conflictDetectionService
                .checkSameTeacher(studentId, courseId, semester);

        // 断言：无冲突
        assertFalse(result.getHasConflict(), "同教师但时间不冲突，不应该有冲突");
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建课程时间表对象
     */
    private CourseSchedule createSchedule(Long courseId, Integer weekDay, 
                                          Integer startWeek, Integer endWeek,
                                          LocalTime startTime, LocalTime endTime) {
        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourseId(courseId);
        schedule.setWeekDay(weekDay);
        schedule.setStartWeek(startWeek);
        schedule.setEndWeek(endWeek);
        schedule.setStartTime(startTime);
        schedule.setEndTime(endTime);
        return schedule;
    }
}
