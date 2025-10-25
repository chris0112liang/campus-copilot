package com.smartcampus.data.service;

import com.smartcampus.data.dto.RiskAssessmentDTO;
import com.smartcampus.data.entity.StudentRiskProfile;
import com.smartcampus.data.mapper.StudentRiskProfileMapper;
import com.smartcampus.data.mapper.WarningRuleMapper;
import com.smartcampus.data.service.impl.RiskAssessmentServiceImpl;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.entity.StudentCredits;
import com.smartcampus.edu.entity.StudentProfile;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.mapper.StudentCreditsMapper;
import com.smartcampus.edu.mapper.StudentProfileMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 风险评估服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("风险评估服务测试")
class RiskAssessmentServiceTest {

    private RiskAssessmentService riskAssessmentService;

    @Mock private StudentProfileMapper studentProfileMapper;
    @Mock private ScoreMapper scoreMapper;
    @Mock private StudentCreditsMapper studentCreditsMapper;
    @Mock private StudentRiskProfileMapper studentRiskProfileMapper;
    @Mock private WarningRuleMapper warningRuleMapper;

    @BeforeEach
    void setUp() {
        riskAssessmentService = new RiskAssessmentServiceImpl(
                studentRiskProfileMapper,
                null, // warningRuleMapper 目前未直接使用
                studentProfileMapper,
                scoreMapper,
                studentCreditsMapper
        );

        // 学生存在（为所有ID构造一个存在的档案）
        lenient().when(studentProfileMapper.selectById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            StudentProfile s = new StudentProfile();
            s.setId(id);
            s.setStudentNo("S" + id);
            return s;
        });

        // 默认成绩列表为空
        lenient().when(scoreMapper.selectList(any())).thenReturn(Collections.emptyList());

        // 学分（默认80学分进度）
        StudentCredits credits = new StudentCredits();
        credits.setStudentId(1L);
        credits.setTotalCreditsEarned(new BigDecimal("80"));
        lenient().when(studentCreditsMapper.selectOne(any())).thenReturn(credits);

        // 高风险学生列表（演示用途）
        StudentRiskProfile p = new StudentRiskProfile();
        p.setStudentId(1L); p.setSemester("2025-1"); p.setRiskLevel("HIGH");
        lenient().when(studentRiskProfileMapper.selectHighRiskStudents(eq("2025-1"), any())).thenReturn(Arrays.asList(p));
    }

    @Test
    @DisplayName("测试挂科风险评估 - 正常情况")
    void testAssessFailRisk_Normal() {
        // Given: 一个学生ID和学期
        Long studentId = 1L;
        String semester = "2025-1";

        // When: 评估挂科风险
        RiskAssessmentDTO result = riskAssessmentService.assessFailRisk(studentId, semester);

        // Then: 应返回风险评估结果
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertEquals(semester, result.getSemester());
        assertNotNull(result.getFailRiskScore());
        assertTrue(result.getFailRiskScore().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(result.getFailRiskScore().compareTo(new BigDecimal("100")) <= 0);
        assertNotNull(result.getRiskLevel());
    }

    @Test
    @DisplayName("测试挂科风险评估 - 低风险学生")
    void testAssessFailRisk_LowRisk() {
        // Given: 一个成绩优秀的学生（假设学号=1，GPA高）
        Long studentId = 1L;
        String semester = "2025-1";

        // When: 评估挂科风险（默认成绩为空 -> 风险低）
        RiskAssessmentDTO result = riskAssessmentService.assessFailRisk(studentId, semester);

        // Then: 风险分数应较低
        assertNotNull(result);
        assertTrue(result.getFailRiskScore().compareTo(new BigDecimal("30")) < 0,
                "优秀学生的挂科风险分数应小于30");
        assertEquals("LOW", result.getRiskLevel());
    }

    @Test
    @DisplayName("测试挂科风险评估 - 高风险学生")
    void testAssessFailRisk_HighRisk() {
        // Given: 一个成绩差的学生（假设学号=999，有多门挂科）
        Long studentId = 999L;
        String semester = "2025-1";

        // Stub: 为999L返回较差的成绩
        // 提供更极端的低分样本，确保风险值显著升高
        java.util.List<Score> lows = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Score s = new Score(); s.setStudentId(999L); s.setSemester("2025-1"); s.setTotalScore(new BigDecimal("10")); s.setGpa(new BigDecimal("1.0"));
            lows.add(s);
        }
        when(scoreMapper.selectList(any())).thenReturn(lows);

        // When: 评估挂科风险
        RiskAssessmentDTO result = riskAssessmentService.assessFailRisk(studentId, semester);

        // Then: 风险分数应较高
        assertNotNull(result);
        assertTrue(result.getFailRiskScore().compareTo(new BigDecimal("60")) > 0,
                "成绩差的学生挂科风险分数应大于60");
        assertTrue(Arrays.asList("HIGH", "CRITICAL").contains(result.getRiskLevel()));
    }

    @Test
    @DisplayName("测试辍学风险评估")
    void testAssessDropoutRisk() {
        // Given: 一个学生ID和学期
        Long studentId = 1L;
        String semester = "2025-1";

        // When: 评估辍学风险
        RiskAssessmentDTO result = riskAssessmentService.assessDropoutRisk(studentId, semester);

        // Then: 应返回风险评估结果
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertEquals(semester, result.getSemester());
        assertNotNull(result.getDropoutRiskScore());
        assertTrue(result.getDropoutRiskScore().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(result.getDropoutRiskScore().compareTo(new BigDecimal("100")) <= 0);
    }

    @Test
    @DisplayName("测试就业困难风险评估")
    void testAssessEmploymentRisk() {
        // Given: 一个学生ID
        Long studentId = 1L;

        // When: 评估就业困难风险
        RiskAssessmentDTO result = riskAssessmentService.assessEmploymentRisk(studentId);

        // Then: 应返回风险评估结果
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertNotNull(result.getEmploymentRiskScore());
        assertTrue(result.getEmploymentRiskScore().compareTo(BigDecimal.ZERO) >= 0);
        assertTrue(result.getEmploymentRiskScore().compareTo(new BigDecimal("100")) <= 0);
    }

    @Test
    @DisplayName("测试综合风险评估")
    void testComprehensiveAssessment() {
        // Given: 一个学生ID和学期
        Long studentId = 1L;
        String semester = "2025-1";

        // Stub: 提供一些成绩以生成非空风险因素
        Score high1 = new Score(); high1.setStudentId(1L); high1.setSemester("2025-1"); high1.setTotalScore(new BigDecimal("85")); high1.setGpa(new BigDecimal("3.5"));
        Score high2 = new Score(); high2.setStudentId(1L); high2.setSemester("2025-1"); high2.setTotalScore(new BigDecimal("90")); high2.setGpa(new BigDecimal("3.8"));
        when(scoreMapper.selectList(any())).thenReturn(Arrays.asList(high1, high2));

        // When: 进行综合风险评估
        RiskAssessmentDTO result = riskAssessmentService.comprehensiveAssessment(studentId, semester);

        // Then: 应返回包含所有风险类型的评估结果
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertEquals(semester, result.getSemester());
        assertNotNull(result.getFailRiskScore());
        assertNotNull(result.getDropoutRiskScore());
        assertNotNull(result.getEmploymentRiskScore());
        assertNotNull(result.getRiskLevel());
        assertNotNull(result.getRiskFactors());
        assertFalse(result.getRiskFactors().isEmpty());
        assertNotNull(result.getRecommendations());
        assertFalse(result.getRecommendations().isEmpty());
    }

    @Test
    @DisplayName("测试批量风险评估")
    void testBatchAssessment() {
        // Given: 多个学生ID
        List<Long> studentIds = Arrays.asList(1L, 2L, 3L);
        String semester = "2025-1";

        // When: 批量评估
        List<RiskAssessmentDTO> results = riskAssessmentService.batchAssessment(studentIds, semester);

        // Then: 应返回所有学生的评估结果
        assertNotNull(results);
        assertEquals(3, results.size());
        results.forEach(result -> {
            assertNotNull(result.getStudentId());
            assertTrue(studentIds.contains(result.getStudentId()));
            assertEquals(semester, result.getSemester());
            assertNotNull(result.getRiskLevel());
        });
    }

    @Test
    @DisplayName("测试获取高风险学生列表")
    void testGetHighRiskStudents() {
        // Given: 学期和风险类型
        String semester = "2025-1";
        String riskType = "FAIL";
        String riskLevel = "HIGH";

        // When: 获取高风险学生
        List<RiskAssessmentDTO> results = riskAssessmentService.getHighRiskStudents(semester, riskType, riskLevel);

        // Then: 应返回高风险学生列表
        assertNotNull(results);
        results.forEach(result -> {
            assertEquals(semester, result.getSemester());
            assertTrue(Arrays.asList("HIGH", "CRITICAL").contains(result.getRiskLevel()));
        });
    }

    @Test
    @DisplayName("测试空学生ID - 应抛出异常")
    void testAssessFailRisk_NullStudentId() {
        // Given: 空学生ID
        Long studentId = null;
        String semester = "2025-1";

        // When & Then: 应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            riskAssessmentService.assessFailRisk(studentId, semester);
        });
    }

    @Test
    @DisplayName("测试空学期 - 应抛出异常")
    void testAssessFailRisk_NullSemester() {
        // Given: 空学期
        Long studentId = 1L;
        String semester = null;

        // When & Then: 应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            riskAssessmentService.assessFailRisk(studentId, semester);
        });
    }
}
