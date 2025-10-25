package com.smartcampus.enrollment.integration.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.enrollment.integration.EducationSystemAdapter;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 教务系统适配器真实实现
 * <p>
 * 集成smart-campus-edu模块，检查学生真实毕业资格。
 * 通过配置 enrollment.integration.education.use-real=true 启用。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-23
 * @description TDD开发 - 教务系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.education.use-real", havingValue = "true")
public class RealEducationSystemAdapter implements EducationSystemAdapter {

    private final StudentCreditsMapper studentCreditsMapper;
    private final StudentProfileMapper studentProfileMapper;

    /**
     * 毕业学分要求（可通过配置文件覆盖）
     */
    private static final Integer DEFAULT_REQUIRED_CREDITS = 140;

    @Override
    public GraduationQualificationResult checkGraduationQualification(Long studentId) {
        log.info("【真实实现】检查学生毕业资格: studentId={}", studentId);

        try {
            // 1. 查询学生档案
            StudentProfile profile = studentProfileMapper.selectOne(
                    new LambdaQueryWrapper<StudentProfile>()
                            .eq(StudentProfile::getStudentId, studentId)
                            .eq(StudentProfile::getDeleted, 0)
            );

            if (profile == null) {
                log.warn("学生档案不存在: studentId={}", studentId);
                return GraduationQualificationResult.notQualified("学生档案不存在");
            }

            // 2. 查询学生学分统计（查询最新学期）
            StudentCredits credits = studentCreditsMapper.selectOne(
                    new LambdaQueryWrapper<StudentCredits>()
                            .eq(StudentCredits::getStudentId, studentId)
                            .orderByDesc(StudentCredits::getSemester)
                            .last("LIMIT 1")
            );

            if (credits == null) {
                log.warn("未找到学生学分记录: studentId={}", studentId);
                return GraduationQualificationResult.notQualified("未找到学分记录");
            }

            // 3. 检查学分是否达标
            Integer earnedCredits = credits.getTotalCreditsEarned() != null 
                    ? credits.getTotalCreditsEarned().intValue() : 0;
            Integer requiredCredits = DEFAULT_REQUIRED_CREDITS;

            if (earnedCredits < requiredCredits) {
                String reason = String.format("学分不足：已获得%d学分，需要%d学分", 
                        earnedCredits, requiredCredits);
                log.info("毕业资格检查失败: studentId={}, reason={}", studentId, reason);
                
                GraduationQualificationResult result = GraduationQualificationResult.notQualified(reason);
                result.setEarnedCredits(earnedCredits);
                result.setRequiredCredits(requiredCredits);
                result.setFailedCourseCount(credits.getFailedCourses() != null ? credits.getFailedCourses() : 0);
                return result;
            }

            // 4. 检查是否有挂科课程（必修课不能挂科）
            Integer failedCourseCount = credits.getFailedCourses();
            if (failedCourseCount != null && failedCourseCount > 0) {
                String reason = String.format("存在%d门未通过的必修课程", failedCourseCount);
                log.info("毕业资格检查失败: studentId={}, reason={}", studentId, reason);
                
                GraduationQualificationResult result = GraduationQualificationResult.notQualified(reason);
                result.setEarnedCredits(earnedCredits);
                result.setRequiredCredits(requiredCredits);
                result.setFailedCourseCount(failedCourseCount);
                return result;
            }

            // 5. 通过所有检查
            log.info("毕业资格检查通过: studentId={}, earnedCredits={}/{}, failedCourses={}", 
                    studentId, earnedCredits, requiredCredits, failedCourseCount);
            
            GraduationQualificationResult result = GraduationQualificationResult.qualified();
            result.setEarnedCredits(earnedCredits);
            result.setRequiredCredits(requiredCredits);
            result.setFailedCourseCount(failedCourseCount != null ? failedCourseCount : 0);
            return result;

        } catch (Exception e) {
            log.error("检查毕业资格异常: studentId={}", studentId, e);
            return GraduationQualificationResult.notQualified("系统异常，请联系管理员");
        }
    }
}
