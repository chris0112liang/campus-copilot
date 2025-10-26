package com.smartcampus.enrollment.integration.impl;

import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import com.smartcampus.edu.service.StudentCreditsCalculationService;
import com.smartcampus.edu.vo.StudentCreditsVO;
import com.smartcampus.enrollment.integration.EducationSystemAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 教务系统适配器默认实现（真实实现）
 * <p>
 * 调用edu模块的真实Service，查询学生学分和成绩信息。
 * 可以通过实现EducationSystemAdapter接口并注册为Bean来替换此默认实现。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 教务系统适配器真实实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "enrollment.integration.education.use-real", havingValue = "false", matchIfMissing = true)
public class DefaultEducationSystemAdapter implements EducationSystemAdapter {

    private final StudentCreditsCalculationService creditsService;
    private final StudentProfileMapper studentProfileMapper;

    @Override
    public GraduationQualificationResult checkGraduationQualification(Long studentId) {
        log.info("✅ 【真实实现】检查学生毕业资格: studentId={}", studentId);

        try {
            // 1. 查询学生档案，获取专业要求学分
            StudentProfile profile = studentProfileMapper.selectById(studentId);
            if (profile == null) {
                log.warn("学生档案不存在: studentId={}", studentId);
                return GraduationQualificationResult.notQualified("学生档案不存在");
            }

            // 2. 计算学生实际获得学分（查询所有学期）
            StudentCreditsVO credits = creditsService.calculateCredits(studentId, null);

            // 3. 获取专业要求学分（从专业配置或使用默认值140）
            int requiredCredits = 140; // 默认值，实际应从major表查询
            BigDecimal earnedCredits = credits.getTotalCreditsEarned(); // 使用正确的字段名
            int failedCourseCount = credits.getFailedCourses() != null ? credits.getFailedCourses() : 0; // 使用正确的字段名

            // 4. 判断是否满足毕业条件
            boolean qualified = earnedCredits.compareTo(new BigDecimal(requiredCredits)) >= 0
                    && failedCourseCount == 0;

            GraduationQualificationResult result;
            if (qualified) {
                result = GraduationQualificationResult.qualified();
                log.info("✅ 毕业资格检查通过: studentId={}, earnedCredits={}/{}, failedCourses={}",
                        studentId, earnedCredits, requiredCredits, failedCourseCount);
            } else {
                String reason = buildNotQualifiedReason(earnedCredits, requiredCredits, failedCourseCount);
                result = GraduationQualificationResult.notQualified(reason);
                log.warn("❌ 毕业资格检查未通过: studentId={}, reason={}", studentId, reason);
            }

            result.setEarnedCredits(earnedCredits.intValue());
            result.setRequiredCredits(requiredCredits);
            result.setFailedCourseCount(failedCourseCount);

            return result;

        } catch (Exception e) {
            log.error("检查毕业资格失败: studentId={}", studentId, e);
            return GraduationQualificationResult.notQualified("系统异常: " + e.getMessage());
        }
    }

    /**
     * 构建不满足毕业条件的原因
     */
    private String buildNotQualifiedReason(BigDecimal earnedCredits, int requiredCredits, int failedCourseCount) {
        StringBuilder reason = new StringBuilder();

        if (earnedCredits.compareTo(new BigDecimal(requiredCredits)) < 0) {
            BigDecimal lackCredits = new BigDecimal(requiredCredits).subtract(earnedCredits);
            reason.append("学分不足，还需").append(lackCredits).append("学分");
        }

        if (failedCourseCount > 0) {
            if (reason.length() > 0) {
                reason.append("；");
            }
            reason.append("存在").append(failedCourseCount).append("门挂科课程");
        }

        return reason.toString();
    }
}
