package com.smartcampus.edu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.*;
import com.smartcampus.edu.mapper.*;
import com.smartcampus.edu.service.EnrollmentValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 选课校验服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 实现选课的11项校验逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnrollmentValidationServiceImpl implements EnrollmentValidationService {

    private final StudentProfileMapper studentProfileMapper;
    private final CourseOfferingRuleMapper courseOfferingRuleMapper;
    private final CourseScheduleMapper courseScheduleMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final EnrollmentConstraintMapper enrollmentConstraintMapper;
    private final CourseMapper courseMapper;
    private final ScoreMapper scoreMapper;

    @Override
    public void validateEnrollment(Long studentId, Course course) {
        log.info("开始执行选课校验，学生ID: {}, 课程ID: {}", studentId, course.getId());

        // 校验5：专业限制检查
        validateMajorRestriction(studentId, course.getId());

        // 校验6：年级限制检查
        validateGradeRestriction(studentId, course.getId());

        // 校验7：前置课程检查
        validatePrerequisiteCourses(studentId, course.getId());

        // 校验8：互斥课程检查
        validateExcludeCourses(studentId, course.getId(), course.getSemester());

        // 校验9：学分上限检查
        validateCreditLimit(studentId, course.getId(), course.getSemester());

        // 校验10：课程数量上限检查
        validateCourseCountLimit(studentId, course.getSemester());

        // 校验11：时间冲突检查
        validateTimeConflict(studentId, course.getId(), course.getSemester());

        // 校验12（可选）：学费欠费检查
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        if (profile != null) {
            EnrollmentConstraint constraint = enrollmentConstraintMapper.selectByGrade(profile.getGrade());
            if (constraint != null && Boolean.TRUE.equals(constraint.getCheckTuitionPayment())) {
                validateTuitionPayment(studentId);
            }
        }

        log.info("选课校验全部通过，学生ID: {}, 课程ID: {}", studentId, course.getId());
    }

    @Override
    public void validateMajorRestriction(Long studentId, Long courseId) {
        // 查询课程开设规则
        CourseOfferingRule rule = courseOfferingRuleMapper.selectByCourseId(courseId);
        if (rule == null || !StringUtils.hasText(rule.getTargetMajorIds())) {
            // 没有专业限制，通过校验
            return;
        }

        // 查询学生专业
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        if (profile == null || profile.getMajorId() == null) {
            throw new BusinessException("学生档案信息不完整，无法选课");
        }

        // 解析允许的专业列表
        List<Long> allowedMajorIds = JSON.parseArray(rule.getTargetMajorIds(), Long.class);
        if (!allowedMajorIds.contains(profile.getMajorId())) {
            throw new BusinessException("该课程仅限特定专业学生选课，您的专业不符合要求");
        }

        log.debug("专业限制校验通过，学生专业ID: {}", profile.getMajorId());
    }

    @Override
    public void validateGradeRestriction(Long studentId, Long courseId) {
        // 查询课程开设规则
        CourseOfferingRule rule = courseOfferingRuleMapper.selectByCourseId(courseId);
        if (rule == null || !StringUtils.hasText(rule.getTargetGrades())) {
            // 没有年级限制，通过校验
            return;
        }

        // 查询学生年级
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        if (profile == null || profile.getGrade() == null) {
            throw new BusinessException("学生档案信息不完整，无法选课");
        }

        // 计算当前是第几年级（入学年份与当前年份差+1）
        int currentYear = java.time.Year.now().getValue();
        int gradeYear = currentYear - profile.getGrade() + 1; // 如2024级在2025年是1年级

        // 解析允许的年级列表
        List<Integer> allowedGrades = JSON.parseArray(rule.getTargetGrades(), Integer.class);
        if (!allowedGrades.contains(gradeYear)) {
            throw new BusinessException(String.format("该课程仅限%s年级学生选课，您是%d年级", 
                allowedGrades.stream().map(String::valueOf).collect(Collectors.joining("、")), 
                gradeYear));
        }

        log.debug("年级限制校验通过，学生年级: {}", gradeYear);
    }

    @Override
    public void validatePrerequisiteCourses(Long studentId, Long courseId) {
        // 查询课程开设规则
        CourseOfferingRule rule = courseOfferingRuleMapper.selectByCourseId(courseId);
        if (rule == null || !StringUtils.hasText(rule.getPrerequisiteCourseIds())) {
            // 没有前置课程要求，通过校验
            return;
        }

        // 解析前置课程列表
        List<Long> prerequisiteCourseIds = JSON.parseArray(rule.getPrerequisiteCourseIds(), Long.class);
        if (CollectionUtils.isEmpty(prerequisiteCourseIds)) {
            return;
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
        Integer logic = rule.getPrerequisiteLogic() != null ? rule.getPrerequisiteLogic() : 0;
        
        if (logic == 0) {
            // 全部通过：检查是否所有前置课程都已通过
            List<Long> notPassedIds = prerequisiteCourseIds.stream()
                    .filter(id -> !passedCourseIds.contains(id))
                    .collect(Collectors.toList());
            
            if (!notPassedIds.isEmpty()) {
                // 查询未通过课程的名称
                List<Course> notPassedCourses = courseMapper.selectBatchIds(notPassedIds);
                String courseNames = notPassedCourses.stream()
                        .map(Course::getCourseName)
                        .collect(Collectors.joining("、"));
                throw new BusinessException(String.format("需要先完成前置课程：%s", courseNames));
            }
        } else {
            // 任意一门通过：检查是否至少有一门前置课程通过
            boolean hasAnyPassed = prerequisiteCourseIds.stream()
                    .anyMatch(passedCourseIds::contains);
            
            if (!hasAnyPassed) {
                // 查询所有前置课程名称
                List<Course> prerequisiteCourses = courseMapper.selectBatchIds(prerequisiteCourseIds);
                String courseNames = prerequisiteCourses.stream()
                        .map(Course::getCourseName)
                        .collect(Collectors.joining("、"));
                throw new BusinessException(String.format("需要先完成以下任意一门课程：%s", courseNames));
            }
        }

        log.debug("前置课程校验通过");
    }

    @Override
    public void validateExcludeCourses(Long studentId, Long courseId, String semester) {
        // 查询课程开设规则
        CourseOfferingRule rule = courseOfferingRuleMapper.selectByCourseId(courseId);
        if (rule == null || !StringUtils.hasText(rule.getExcludeCourseIds())) {
            // 没有互斥课程，通过校验
            return;
        }

        // 解析互斥课程列表
        List<Long> excludeCourseIds = JSON.parseArray(rule.getExcludeCourseIds(), Long.class);
        if (CollectionUtils.isEmpty(excludeCourseIds)) {
            return;
        }

        // 查询学生本学期已选的课程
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
            
            throw new BusinessException(String.format("该课程与已选课程《%s》互斥，不能同时选修", conflictCourseName));
        }

        log.debug("互斥课程校验通过");
    }

    @Override
    public void validateCreditLimit(Long studentId, Long courseId, String semester) {
        // 查询学生年级获取对应的约束配置
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        Integer grade = null;
        if (profile != null) {
            grade = profile.getGrade();
        }

        // 查询选课约束配置
        EnrollmentConstraint constraint = enrollmentConstraintMapper.selectByGrade(grade);
        if (constraint == null || constraint.getMaxCreditsPerSemester() == null) {
            // 没有学分上限配置，通过校验
            return;
        }

        // 查询本学期已选课程的总学分
        LambdaQueryWrapper<Enrollment> enrollQuery = new LambdaQueryWrapper<>();
        enrollQuery.eq(Enrollment::getStudentId, studentId)
                   .eq(Enrollment::getSemester, semester)
                   .in(Enrollment::getStatus, 0, 1); // 待审核或已选中
        List<Enrollment> enrollments = enrollmentMapper.selectList(enrollQuery);

        int totalCredits = 0;
        if (!CollectionUtils.isEmpty(enrollments)) {
            List<Long> courseIds = enrollments.stream()
                    .map(Enrollment::getCourseId)
                    .collect(Collectors.toList());
            List<Course> courses = courseMapper.selectBatchIds(courseIds);
            totalCredits = courses.stream()
                    .mapToInt(c -> c.getCredit() != null ? c.getCredit() : 0)
                    .sum();
        }

        // 获取待选课程的学分
        Course currentCourse = courseMapper.selectById(courseId);
        int currentCredit = currentCourse != null && currentCourse.getCredit() != null ? 
                currentCourse.getCredit() : 0;

        // 检查是否超过上限
        int maxCredits = constraint.getMaxCreditsPerSemester();
        if (totalCredits + currentCredit > maxCredits) {
            throw new BusinessException(String.format(
                    "本学期选课学分已达上限，当前已选%d学分，本课程%d学分，上限%d学分",
                    totalCredits, currentCredit, maxCredits));
        }

        log.debug("学分上限校验通过，已选学分: {}, 待选学分: {}, 上限: {}", 
                totalCredits, currentCredit, maxCredits);
    }

    @Override
    public void validateCourseCountLimit(Long studentId, String semester) {
        // 查询学生年级获取对应的约束配置
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        Integer grade = null;
        if (profile != null) {
            grade = profile.getGrade();
        }

        // 查询选课约束配置
        EnrollmentConstraint constraint = enrollmentConstraintMapper.selectByGrade(grade);
        if (constraint == null || constraint.getMaxCoursesPerSemester() == null) {
            // 没有数量上限配置，通过校验
            return;
        }

        // 查询本学期已选课程数量
        LambdaQueryWrapper<Enrollment> enrollQuery = new LambdaQueryWrapper<>();
        enrollQuery.eq(Enrollment::getStudentId, studentId)
                   .eq(Enrollment::getSemester, semester)
                   .in(Enrollment::getStatus, 0, 1); // 待审核或已选中
        long enrolledCount = enrollmentMapper.selectCount(enrollQuery);

        // 检查是否超过上限
        int maxCourses = constraint.getMaxCoursesPerSemester();
        if (enrolledCount >= maxCourses) {
            throw new BusinessException(String.format(
                    "本学期选课数量已达上限，当前已选%d门课程，上限%d门",
                    enrolledCount, maxCourses));
        }

        log.debug("课程数量上限校验通过，已选课程数: {}, 上限: {}", enrolledCount, maxCourses);
    }

    @Override
    public void validateTimeConflict(Long studentId, Long courseId, String semester) {
        // 检查是否允许时间冲突
        StudentProfile profile = studentProfileMapper.selectByStudentId(studentId);
        Integer grade = null;
        if (profile != null) {
            grade = profile.getGrade();
        }

        EnrollmentConstraint constraint = enrollmentConstraintMapper.selectByGrade(grade);
        if (constraint != null && Boolean.TRUE.equals(constraint.getAllowTimeConflict())) {
            // 允许时间冲突，跳过校验
            return;
        }

        // 查询待选课程的上课时间
        List<CourseSchedule> targetSchedules = courseScheduleMapper.selectByCourseId(courseId);
        if (CollectionUtils.isEmpty(targetSchedules)) {
            // 没有设置上课时间，通过校验
            return;
        }

        // 查询学生已选课程的所有上课时间
        List<CourseSchedule> existingSchedules = courseScheduleMapper.selectStudentSchedule(studentId, semester);
        if (CollectionUtils.isEmpty(existingSchedules)) {
            // 学生还没有选课，通过校验
            return;
        }

        // 检查时间冲突
        for (CourseSchedule targetSchedule : targetSchedules) {
            for (CourseSchedule existingSchedule : existingSchedules) {
                if (isTimeConflict(targetSchedule, existingSchedule)) {
                    // 查询冲突课程名称
                    Course conflictCourse = courseMapper.selectById(existingSchedule.getCourseId());
                    String conflictCourseName = conflictCourse != null ? conflictCourse.getCourseName() : "未知课程";
                    
                    throw new BusinessException(String.format(
                            "该课程与已选课程《%s》上课时间冲突（星期%d %s-%s）",
                            conflictCourseName,
                            existingSchedule.getWeekDay(),
                            existingSchedule.getStartTime(),
                            existingSchedule.getEndTime()));
                }
            }
        }

        log.debug("时间冲突校验通过");
    }

    @Override
    public void validateTuitionPayment(Long studentId) {
        // 预留接口，待学费管理模块实现后补充
        // 可以查询学费缴纳记录，检查是否有欠费
        log.debug("学费欠费校验（暂未实现）");
    }

    /**
     * 判断两个时间段是否冲突
     * 
     * @param schedule1 时间段1
     * @param schedule2 时间段2
     * @return true-冲突，false-不冲突
     */
    private boolean isTimeConflict(CourseSchedule schedule1, CourseSchedule schedule2) {
        // 首先检查星期几是否相同
        if (!schedule1.getWeekDay().equals(schedule2.getWeekDay())) {
            return false;
        }

        // 检查周次是否重叠
        if (!isWeekOverlap(schedule1.getStartWeek(), schedule1.getEndWeek(),
                schedule2.getStartWeek(), schedule2.getEndWeek())) {
            return false;
        }

        // 检查时间段是否重叠
        return isTimeOverlap(schedule1.getStartTime(), schedule1.getEndTime(),
                schedule2.getStartTime(), schedule2.getEndTime());
    }

    /**
     * 判断两个周次范围是否重叠
     */
    private boolean isWeekOverlap(int start1, int end1, int start2, int end2) {
        return start1 <= end2 && start2 <= end1;
    }

    /**
     * 判断两个时间段是否重叠
     * 重叠条件：(start1 < end2) AND (start2 < end1)
     */
    private boolean isTimeOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
