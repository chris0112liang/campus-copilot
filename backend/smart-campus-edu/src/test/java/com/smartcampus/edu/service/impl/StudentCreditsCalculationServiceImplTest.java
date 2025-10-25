package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.converter.StudentCreditsConverter;
import com.smartcampus.edu.entity.*;
import com.smartcampus.edu.mapper.*;
import com.smartcampus.edu.vo.StudentCreditsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 学分计算服务测试 - BaSui的TDD实践
 * 
 * 测试目标：
 * 1. 加权GPA计算（核心占位符算法）
 * 2. 学分统计的准确性
 * 3. 挂科统计的准确性
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-23
 */
@DisplayName("学分计算服务测试 - TDD加权GPA算法")
class StudentCreditsCalculationServiceImplTest extends BaseTest {

    @Mock
    private ScoreMapper scoreMapper;

    @Mock
    private CourseCategoryMapper categoryMapper;

    @Mock
    private StudentCreditsMapper creditsMapper;

    @Mock
    private StudentProfileMapper studentProfileMapper;

    @Mock
    private StudentCreditsConverter converter;

    @InjectMocks
    private StudentCreditsCalculationServiceImpl calculationService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        ReflectionTestUtils.setField(calculationService, "scoreMapper", scoreMapper);
    }

    /**
     * 测试1：加权GPA计算 - 不同学分课程的加权平均
     * 
     * 场景：学生选了3门课程，学分和成绩不同
     * - 课程A：3学分，90分（4.0绩点）
     * - 课程B：2学分，75分（2.0绩点）
     * - 课程C：4学分，85分（3.0绩点）
     * 
     * 加权GPA = (3×4.0 + 2×2.0 + 4×3.0) / (3+2+4) = 28.0/9 = 3.11
     */
    @Test
    @DisplayName("加权GPA计算 - 不同学分课程加权平均")
    void testCalculateWeightedGPA_WithDifferentCredits() {
        // Given: 准备测试数据
        Long studentId = 1L;
        String semester = "2025-1";

        // 学生档案
        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setClassId(1L);

        // 3门课程成绩
        List<Score> scores = new ArrayList<>();
        
        // 课程A: 3学分, 90分
        Score score1 = new Score();
        score1.setStudentId(studentId);
        score1.setCourseId(1L);
        score1.setScore(new BigDecimal("90"));
        score1.setSemester("2025-1");
        scores.add(score1);

        // 课程B: 2学分, 75分
        Score score2 = new Score();
        score2.setStudentId(studentId);
        score2.setCourseId(2L);
        score2.setScore(new BigDecimal("75"));
        score2.setSemester("2025-1");
        scores.add(score2);

        // 课程C: 4学分, 85分
        Score score3 = new Score();
        score3.setStudentId(studentId);
        score3.setCourseId(3L);
        score3.setScore(new BigDecimal("85"));
        score3.setSemester("2025-1");
        scores.add(score3);

        // 课程分类（学分信息）
        CourseCategory category1 = new CourseCategory();
        category1.setCourseId(1L);
        category1.setCredits(new BigDecimal("3"));
        category1.setCategoryType("MAJOR_REQUIRED");

        CourseCategory category2 = new CourseCategory();
        category2.setCourseId(2L);
        category2.setCredits(new BigDecimal("2"));
        category2.setCategoryType("MAJOR_REQUIRED");

        CourseCategory category3 = new CourseCategory();
        category3.setCourseId(3L);
        category3.setCredits(new BigDecimal("4"));
        category3.setCategoryType("MAJOR_REQUIRED");

        // Mock行为
        when(studentProfileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(scoreMapper.selectList(any())).thenReturn(scores);
        when(categoryMapper.selectByCourseAndMajor(1L, 1L)).thenReturn(category1);
        when(categoryMapper.selectByCourseAndMajor(2L, 1L)).thenReturn(category2);
        when(categoryMapper.selectByCourseAndMajor(3L, 1L)).thenReturn(category3);
        when(creditsMapper.selectByStudentAndSemester(studentId, semester)).thenReturn(null);
        when(creditsMapper.selectMajorRank(studentId, 1L, semester)).thenReturn(1);
        when(creditsMapper.selectClassRank(studentId, 1L, semester)).thenReturn(1);
        when(creditsMapper.insert(any(StudentCredits.class))).thenReturn(1);

        // 准备转换器返回的VO
        StudentCreditsVO mockVO = new StudentCreditsVO();
        mockVO.setStudentId(studentId);
        when(converter.toVO(any(), any())).thenAnswer(invocation -> {
            StudentCredits credits = invocation.getArgument(0);
            StudentCreditsVO vo = new StudentCreditsVO();
            vo.setStudentId(credits.getStudentId());
            vo.setTotalCreditsEarned(credits.getTotalCreditsEarned());
            vo.setAvgGpa(credits.getAvgGpa());
            vo.setWeightedGpa(credits.getWeightedGpa());
            return vo;
        });

        // When: 执行计算
        StudentCreditsVO result = calculationService.calculateCredits(studentId, semester);

        // Then: 验证加权GPA
        assertNotNull(result, "结果不能为null");
        assertNotNull(result.getWeightedGpa(), "加权GPA不能为null");
        
        // 期望值：(3×4.0 + 2×2.0 + 4×3.0) / 9 = 3.11
        BigDecimal expectedWeightedGpa = new BigDecimal("3.11");
        assertEquals(0, expectedWeightedGpa.compareTo(result.getWeightedGpa()),
                "加权GPA应该是3.11，实际是：" + result.getWeightedGpa());

        // 验证加权GPA不等于简单平均GPA
        assertNotEquals(result.getAvgGpa(), result.getWeightedGpa(),
                "加权GPA不应该等于简单平均GPA");

        // 验证总学分
        BigDecimal expectedCredits = new BigDecimal("9");
        assertEquals(0, expectedCredits.compareTo(result.getTotalCreditsEarned()),
                "总学分应该是9");
    }

    /**
     * 测试2：加权GPA计算 - 包含挂科课程
     * 
     * 场景：学生有挂科课程
     * - 课程A：3学分，90分（4.0绩点）✅通过
     * - 课程B：2学分，55分（0.0绩点）❌挂科
     * - 课程C：4学分，85分（3.0绩点）✅通过
     * 
     * 加权GPA = (3×4.0 + 2×0.0 + 4×3.0) / (3+2+4) = 24.0/9 = 2.67
     * 注意：挂科课程也参与GPA计算！
     */
    @Test
    @DisplayName("加权GPA计算 - 包含挂科课程")
    void testCalculateWeightedGPA_WithFailedCourse() {
        // Given
        Long studentId = 2L;
        String semester = "2025-1";

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);
        profile.setClassId(1L);

        List<Score> scores = new ArrayList<>();
        
        Score score1 = new Score();
        score1.setStudentId(studentId);
        score1.setCourseId(1L);
        score1.setScore(new BigDecimal("90"));
        scores.add(score1);

        // 挂科课程
        Score score2 = new Score();
        score2.setStudentId(studentId);
        score2.setCourseId(2L);
        score2.setScore(new BigDecimal("55"));
        scores.add(score2);

        Score score3 = new Score();
        score3.setStudentId(studentId);
        score3.setCourseId(3L);
        score3.setScore(new BigDecimal("85"));
        scores.add(score3);

        CourseCategory category1 = new CourseCategory();
        category1.setCredits(new BigDecimal("3"));
        category1.setCategoryType("MAJOR_REQUIRED");

        CourseCategory category2 = new CourseCategory();
        category2.setCredits(new BigDecimal("2"));
        category2.setCategoryType("MAJOR_REQUIRED");

        CourseCategory category3 = new CourseCategory();
        category3.setCredits(new BigDecimal("4"));
        category3.setCategoryType("MAJOR_REQUIRED");

        when(studentProfileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(scoreMapper.selectList(any())).thenReturn(scores);
        when(categoryMapper.selectByCourseAndMajor(1L, 1L)).thenReturn(category1);
        when(categoryMapper.selectByCourseAndMajor(2L, 1L)).thenReturn(category2);
        when(categoryMapper.selectByCourseAndMajor(3L, 1L)).thenReturn(category3);
        when(creditsMapper.selectByStudentAndSemester(studentId, semester)).thenReturn(null);
        when(creditsMapper.insert(any(StudentCredits.class))).thenReturn(1);

        when(converter.toVO(any(), any())).thenAnswer(invocation -> {
            StudentCredits credits = invocation.getArgument(0);
            StudentCreditsVO vo = new StudentCreditsVO();
            vo.setWeightedGpa(credits.getWeightedGpa());
            vo.setFailedCourses(credits.getFailedCourses());
            vo.setFailedCredits(credits.getFailedCredits());
            return vo;
        });

        // When
        StudentCreditsVO result = calculationService.calculateCredits(studentId, semester);

        // Then: 验证加权GPA（挂科课程也参与计算）
        // (3×4.0 + 2×0.0 + 4×3.0) / 9 = 2.67
        BigDecimal expectedWeightedGpa = new BigDecimal("2.67");
        assertEquals(0, expectedWeightedGpa.compareTo(result.getWeightedGpa()),
                "包含挂科的加权GPA应该是2.67");

        // 验证挂科统计
        assertEquals(1, result.getFailedCourses(), "应该有1门挂科课程");
        assertEquals(0, new BigDecimal("2").compareTo(result.getFailedCredits()),
                "挂科学分应该是2");
    }

    /**
     * 测试3：加权GPA计算 - 所有课程相同学分
     * 
     * 场景：所有课程学分相同时，加权GPA应该等于简单平均GPA
     * - 课程A：3学分，90分（4.0绩点）
     * - 课程B：3学分，80分（3.0绩点）
     * - 课程C：3学分，70分（2.0绩点）
     * 
     * 加权GPA = 简单平均GPA = (4.0+3.0+2.0)/3 = 3.0
     */
    @Test
    @DisplayName("加权GPA计算 - 相同学分时等于简单平均")
    void testCalculateWeightedGPA_SameCredits() {
        // Given
        Long studentId = 3L;
        String semester = "2025-1";

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);

        List<Score> scores = new ArrayList<>();
        scores.add(createScore(studentId, 1L, "90"));
        scores.add(createScore(studentId, 2L, "80"));
        scores.add(createScore(studentId, 3L, "70"));

        CourseCategory category = new CourseCategory();
        category.setCredits(new BigDecimal("3")); // 都是3学分
        category.setCategoryType("MAJOR_REQUIRED");

        when(studentProfileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(scoreMapper.selectList(any())).thenReturn(scores);
        when(categoryMapper.selectByCourseAndMajor(any(), any())).thenReturn(category);
        when(creditsMapper.selectByStudentAndSemester(studentId, semester)).thenReturn(null);
        when(creditsMapper.insert(any(StudentCredits.class))).thenReturn(1);

        when(converter.toVO(any(), any())).thenAnswer(invocation -> {
            StudentCredits credits = invocation.getArgument(0);
            StudentCreditsVO vo = new StudentCreditsVO();
            vo.setAvgGpa(credits.getAvgGpa());
            vo.setWeightedGpa(credits.getWeightedGpa());
            return vo;
        });

        // When
        StudentCreditsVO result = calculationService.calculateCredits(studentId, semester);

        // Then: 学分相同时，加权GPA = 简单平均GPA
        assertEquals(0, result.getAvgGpa().compareTo(result.getWeightedGpa()),
                "学分相同时，加权GPA应该等于简单平均GPA");
        
        BigDecimal expected = new BigDecimal("3.00");
        assertEquals(0, expected.compareTo(result.getWeightedGpa()),
                "GPA应该是3.00");
    }

    /**
     * 测试4：加权GPA计算 - 边界情况：只有一门课程
     */
    @Test
    @DisplayName("加权GPA计算 - 边界情况：单门课程")
    void testCalculateWeightedGPA_SingleCourse() {
        // Given
        Long studentId = 4L;
        String semester = "2025-1";

        StudentProfile profile = new StudentProfile();
        profile.setStudentId(studentId);
        profile.setMajorId(1L);

        List<Score> scores = new ArrayList<>();
        scores.add(createScore(studentId, 1L, "85"));

        CourseCategory category = new CourseCategory();
        category.setCredits(new BigDecimal("3"));
        category.setCategoryType("MAJOR_REQUIRED");

        when(studentProfileMapper.selectByStudentId(studentId)).thenReturn(profile);
        when(scoreMapper.selectList(any())).thenReturn(scores);
        when(categoryMapper.selectByCourseAndMajor(any(), any())).thenReturn(category);
        when(creditsMapper.selectByStudentAndSemester(studentId, semester)).thenReturn(null);
        when(creditsMapper.insert(any(StudentCredits.class))).thenReturn(1);

        when(converter.toVO(any(), any())).thenAnswer(invocation -> {
            StudentCredits credits = invocation.getArgument(0);
            StudentCreditsVO vo = new StudentCreditsVO();
            vo.setWeightedGpa(credits.getWeightedGpa());
            return vo;
        });

        // When
        StudentCreditsVO result = calculationService.calculateCredits(studentId, semester);

        // Then: 单门课程，加权GPA = 该门课GPA = 3.0
        BigDecimal expected = new BigDecimal("3.00");
        assertEquals(0, expected.compareTo(result.getWeightedGpa()),
                "单门课程的加权GPA应该是3.00（85分对应3.0绩点）");
    }

    /**
     * 测试5：加权GPA计算 - 边界情况：没有成绩
     */
    @Test
    @DisplayName("加权GPA计算 - 边界情况：无成绩")
    void testCalculateWeightedGPA_NoScores() {
        // Given
        Long studentId = 5L;
        String semester = "2025-1";

        when(scoreMapper.selectList(any())).thenReturn(new ArrayList<>());
        
        StudentCreditsVO emptyVO = new StudentCreditsVO();
        emptyVO.setStudentId(studentId);
        emptyVO.setAvgGpa(BigDecimal.ZERO);
        emptyVO.setWeightedGpa(BigDecimal.ZERO);
        when(converter.createEmptyVO(studentId, semester)).thenReturn(emptyVO);

        // When
        StudentCreditsVO result = calculationService.calculateCredits(studentId, semester);

        // Then
        assertNotNull(result);
        assertEquals(BigDecimal.ZERO, result.getWeightedGpa(), "无成绩时加权GPA应该是0");
    }

    // ==================== 辅助方法 ====================

    private Score createScore(Long studentId, Long courseId, String score) {
        Score s = new Score();
        s.setStudentId(studentId);
        s.setCourseId(courseId);
        s.setScore(new BigDecimal(score));
        s.setSemester("2025-1");
        return s;
    }
}
