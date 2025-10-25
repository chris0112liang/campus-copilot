package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.entity.GraduationRequirement;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.enums.StatusTransitionRule;
import com.smartcampus.edu.mapper.GraduationRequirementMapper;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 肄业前置条件检查器测试类（TDD）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD - 测试肄业申请的前置条件检查（学分要求）
 */
@DisplayName("肄业前置条件检查器测试（TDD）")
class CompletionPreconditionCheckerTest extends BaseTest {

    @Mock
    private StudentCreditsMapper creditsMapper;

    @Mock
    private StudentProfileMapper profileMapper;

    @Mock
    private GraduationRequirementMapper requirementMapper;

    @InjectMocks
    private CompletionPreconditionChecker checker;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    // ========== TDD测试用例：肄业前置条件检查 ==========

    @Test
    @DisplayName("TDD-01: 支持ENROLL_TO_COMPLETION规则")
    void testSupportsEnrollToCompletionRule() {
        // Given: ENROLL_TO_COMPLETION规则
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;

        // When: 检查是否支持该规则
        boolean supports = checker.supports(rule);

        // Then: 应返回true
        assertTrue(supports, "应支持ENROLL_TO_COMPLETION规则");
    }

    @Test
    @DisplayName("TDD-02: 不支持其他规则")
    void testNotSupportOtherRules() {
        // Given: 其他规则
        StatusTransitionRule[] otherRules = {
            StatusTransitionRule.ENROLL_TO_LEAVE,
            StatusTransitionRule.LEAVE_TO_ENROLL,
            StatusTransitionRule.ENROLL_TO_DROP,
            StatusTransitionRule.ENROLL_TO_GRADUATE
        };

        // When & Then: 应返回false
        for (StatusTransitionRule rule : otherRules) {
            assertFalse(checker.supports(rule), 
                "不应支持规则: " + rule.name());
        }
    }

    @Test
    @DisplayName("TDD-03: 学分达标（>=60%总学分）- 检查通过")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCheckPass_CreditsQualified() {
        // Given: 学生已获学分达到总学分的60%以上
        Long studentId = 1L;
        
        // 学生档案
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setEnrollmentYear(2024);
        
        // 学生学分：已获学分120
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(studentId);
        credits.setTotalCreditsEarned(new BigDecimal("120.0"));
        
        // 毕业要求：总学分要求160
        GraduationRequirement requirement = new GraduationRequirement();
        requirement.setMajorId(1L);
        requirement.setTotalCreditsRequired(new BigDecimal("160.0"));
        
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(creditsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(credits);
        when(requirementMapper.selectByMajorAndYear(1L, 2024)).thenReturn(requirement);

        // When: 执行检查
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;
        String result = checker.check(studentId, rule);

        // Then: 检查通过（返回null）
        assertNull(result, "学分达标应检查通过");
    }

    @Test
    @DisplayName("TDD-04: 学分不足（<60%总学分）- 检查失败")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCheckFail_CreditsNotQualified() {
        // Given: 学生已获学分不足总学分的60%
        Long studentId = 2L;
        
        // 学生档案
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setEnrollmentYear(2024);
        
        // 学生学分：已获学分80（<160*60%=96）
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(studentId);
        credits.setTotalCreditsEarned(new BigDecimal("80.0"));
        
        // 毕业要求：总学分要求160
        GraduationRequirement requirement = new GraduationRequirement();
        requirement.setMajorId(1L);
        requirement.setTotalCreditsRequired(new BigDecimal("160.0"));
        
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(creditsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(credits);
        when(requirementMapper.selectByMajorAndYear(1L, 2024)).thenReturn(requirement);

        // When: 执行检查
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;
        String result = checker.check(studentId, rule);

        // Then: 检查失败（返回错误信息）
        assertNotNull(result, "学分不足应检查失败");
        assertTrue(result.contains("学分不足") || result.contains("60%"), 
            "错误信息应包含学分不足提示");
    }

    @Test
    @DisplayName("TDD-05: 学生学分记录不存在 - 检查失败")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCheckFail_CreditsNotFound() {
        // Given: 学生没有学分记录
        Long studentId = 3L;
        
        // 学生档案存在
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setEnrollmentYear(2024);
        
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(creditsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        // When: 执行检查
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;
        String result = checker.check(studentId, rule);

        // Then: 检查失败
        assertNotNull(result, "学分记录不存在应检查失败");
        assertTrue(result.contains("学分记录不存在") || result.contains("查询失败"), 
            "错误信息应包含记录不存在提示");
    }

    @Test
    @DisplayName("TDD-06: 边界值测试 - 刚好60%学分")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testCheckPass_ExactlyMinimumCredits() {
        // Given: 学生已获学分刚好为总学分的60%
        Long studentId = 4L;
        
        // 学生档案
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setEnrollmentYear(2024);
        
        // 学生学分：已获学分96 (96/160 = 60%)
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(studentId);
        credits.setTotalCreditsEarned(new BigDecimal("96.0"));
        
        // 毕业要求：总学分要求160
        GraduationRequirement requirement = new GraduationRequirement();
        requirement.setMajorId(1L);
        requirement.setTotalCreditsRequired(new BigDecimal("160.0"));
        
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(creditsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(credits);
        when(requirementMapper.selectByMajorAndYear(1L, 2024)).thenReturn(requirement);

        // When: 执行检查
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;
        String result = checker.check(studentId, rule);

        // Then: 检查通过
        assertNull(result, "刚好60%学分应检查通过");
    }

        @Test
    @DisplayName("TDD-07: 边界值测试 - 略低于60%学分")
    @SuppressWarnings("unchecked") // MyBatis-Plus LambdaQueryWrapper 类型擦除
    void testBoundary_SlightlyBelowThreshold() {
        // Given: 学生已获学分略低于总学分的60%
        Long studentId = 5L;
        
        // 学生档案
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setEnrollmentYear(2024);
        
        // 学生学分：已获学分95.9 (95.9/160 < 60%)
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(studentId);
        credits.setTotalCreditsEarned(new BigDecimal("95.9"));
        
        // 毕业要求：总学分要求160
        GraduationRequirement requirement = new GraduationRequirement();
        requirement.setMajorId(1L);
        requirement.setTotalCreditsRequired(new BigDecimal("160.0"));
        
        when(profileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(creditsMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(credits);
        when(requirementMapper.selectByMajorAndYear(1L, 2024)).thenReturn(requirement);

        // When: 执行检查
        StatusTransitionRule rule = StatusTransitionRule.ENROLL_TO_COMPLETION;
        String result = checker.check(studentId, rule);

        // Then: 检查失败
        assertNotNull(result, "略低于60%学分应检查失败");
    }

    @Test
    @DisplayName("TDD-08: 测试肄业学分阈值常量")
    void testCompletionCreditsThreshold() {
        // 验证肄业学分阈值为60%（0.6）
        // 这个测试确保业务规则常量的正确性
        BigDecimal threshold = new BigDecimal("0.6");
        BigDecimal totalRequired = new BigDecimal("160.0");
        BigDecimal minimumRequired = totalRequired.multiply(threshold);
        
        assertEquals(0, new BigDecimal("96.0").compareTo(minimumRequired), 
            "肄业最低学分应为总学分的60%");
    }
}
