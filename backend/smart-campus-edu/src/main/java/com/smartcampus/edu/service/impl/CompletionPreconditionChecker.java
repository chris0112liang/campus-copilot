package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.entity.GraduationRequirement;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.mapper.GraduationRequirementMapper;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.PreconditionChecker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 肄业前置条件检查器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD实现 - 检查肄业申请的前置条件（学分要求）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CompletionPreconditionChecker implements PreconditionChecker {

    private final StudentCreditsMapper creditsMapper;
    private final StudentProfileMapper profileMapper;
    private final GraduationRequirementMapper requirementMapper;

    /**
     * 肄业最低学分要求：总学分的60%
     */
    private static final BigDecimal COMPLETION_CREDITS_THRESHOLD = new BigDecimal("0.6");

    @Override
    public boolean supports(StatusTransitionRule rule) {
        return rule == StatusTransitionRule.ENROLL_TO_COMPLETION;
    }

    @Override
    public String check(Long studentId, StatusTransitionRule rule) {
        log.info("执行肄业前置条件检查，学生ID: {}", studentId);

        // 1. 查询学生档案
        StudentProfile profile = profileMapper.selectByStudentId(studentId);
        if (profile == null) {
            log.warn("学生档案不存在，学生ID: {}", studentId);
            return "学生档案不存在，无法申请肄业";
        }

        // 2. 查询学生学分记录（使用最新学期的记录）
        LambdaQueryWrapper<StudentCredits> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudentCredits::getStudentId, studentId)
               .orderByDesc(StudentCredits::getSemester)
               .last("LIMIT 1");
        StudentCredits credits = creditsMapper.selectOne(wrapper);
        
        if (credits == null) {
            log.warn("学生学分记录不存在，学生ID: {}", studentId);
            return "学生学分记录不存在，无法申请肄业";
        }

        // 3. 查询专业的毕业要求
        GraduationRequirement requirement = requirementMapper.selectByMajorAndYear(
                profile.getMajorId(), 
                profile.getEnrollmentYear()
        );
        
        if (requirement == null) {
            log.warn("未找到专业毕业要求配置，专业ID: {}, 入学年份: {}", 
                    profile.getMajorId(), profile.getEnrollmentYear());
            return "未找到专业毕业要求配置，无法申请肄业";
        }

        // 4. 检查学分是否达到肄业要求（总学分的60%）
        BigDecimal totalCreditsEarned = credits.getTotalCreditsEarned();
        BigDecimal totalCreditsRequired = requirement.getTotalCreditsRequired();

        if (totalCreditsEarned == null || totalCreditsRequired == null) {
            log.warn("学分数据不完整，学生ID: {}, 已获学分: {}, 要求学分: {}", 
                    studentId, totalCreditsEarned, totalCreditsRequired);
            return "学分数据不完整，无法申请肄业";
        }

        // 计算最低学分要求（总学分的60%）
        BigDecimal minimumRequired = totalCreditsRequired
                .multiply(COMPLETION_CREDITS_THRESHOLD)
                .setScale(1, RoundingMode.HALF_UP);

        // 检查是否达标
        if (totalCreditsEarned.compareTo(minimumRequired) < 0) {
            String message = String.format(
                "学分不足，无法申请肄业。当前学分: %.1f，最低要求: %.1f（总学分的60%%）",
                totalCreditsEarned.doubleValue(),
                minimumRequired.doubleValue()
            );
            log.warn("肄业学分检查未通过，学生ID: {}, {}", studentId, message);
            return message;
        }

        log.info("肄业前置条件检查通过，学生ID: {}, 当前学分: {}, 最低要求: {}", 
                studentId, totalCreditsEarned, minimumRequired);
        return null;
    }
}
