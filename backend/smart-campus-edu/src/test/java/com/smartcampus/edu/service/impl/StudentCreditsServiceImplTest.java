package com.smartcampus.edu.service.impl;

import com.smartcampus.edu.BaseTest;
import com.smartcampus.edu.service.StudentCreditsCalculationService;
import com.smartcampus.edu.service.StudentCreditsQueryService;
import com.smartcampus.edu.service.StudentCreditsRankingService;
import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.StudentCreditsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * StudentCreditsServiceImpl Facade层测试
 *
 * 测试Facade层是否正确委托给下层Service
 * 
 * @author BaSui (P2 Refactored)
 * @date 2025-10-16
 */
@DisplayName("学分统计Facade层测试")
class StudentCreditsServiceImplTest extends BaseTest {

    @Mock
    private StudentCreditsCalculationService calculationService;

    @Mock
    private StudentCreditsQueryService queryService;

    @Mock
    private StudentCreditsRankingService rankingService;

    @InjectMocks
    private StudentCreditsServiceImpl creditsService;

    @BeforeEach
    public void setUp() {
        super.setUp();
    }

    @Test
    @DisplayName("计算学分 - 委托给CalculationService")
    void testCalculateCredits() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";
        StudentCreditsVO expected = new StudentCreditsVO();
        expected.setStudentId(studentId);
        expected.setTotalCreditsEarned(new BigDecimal("50"));
        
        when(calculationService.calculateCredits(studentId, semester)).thenReturn(expected);

        // When
        StudentCreditsVO result = creditsService.calculateCredits(studentId, semester);

        // Then
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        verify(calculationService, times(1)).calculateCredits(studentId, semester);
    }

    @Test
    @DisplayName("更新学分 - 委托给CalculationService")
    void testUpdateCreditsOnScorePublish() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";

        // When
        creditsService.updateCreditsOnScorePublish(studentId, semester);

        // Then
        verify(calculationService, times(1)).updateCreditsOnScorePublish(studentId, semester);
    }

    @Test
    @DisplayName("计算GPA - 委托给CalculationService")
    void testCalculateGPA() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";
        BigDecimal expectedGpa = new BigDecimal("3.5");
        
        when(calculationService.calculateGPA(studentId, semester)).thenReturn(expectedGpa);

        // When
        BigDecimal result = creditsService.calculateGPA(studentId, semester);

        // Then
        assertEquals(expectedGpa, result);
        verify(calculationService, times(1)).calculateGPA(studentId, semester);
    }

    @Test
    @DisplayName("学分进度 - 委托给QueryService")
    void testGetCreditProgress() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";
        CreditProgressVO expected = new CreditProgressVO();
        expected.setStudentId(studentId);
        
        when(queryService.getCreditProgress(studentId, semester)).thenReturn(expected);

        // When
        CreditProgressVO result = creditsService.getCreditProgress(studentId, semester);

        // Then
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        verify(queryService, times(1)).getCreditProgress(studentId, semester);
    }

    @Test
    @DisplayName("我的学分 - 委托给QueryService")
    void testGetMyCredits() {
        // Given
        String semester = "2025-1";
        StudentCreditsVO expected = new StudentCreditsVO();
        expected.setStudentId(1L);
        
        when(queryService.getMyCredits(semester)).thenReturn(expected);

        // When
        StudentCreditsVO result = creditsService.getMyCredits(semester);

        // Then
        assertNotNull(result);
        verify(queryService, times(1)).getMyCredits(semester);
    }

    @Test
    @DisplayName("我的学分进度 - 委托给QueryService")
    void testGetMyCreditProgress() {
        // Given
        String semester = "2025-1";
        CreditProgressVO expected = new CreditProgressVO();
        expected.setStudentId(1L);
        
        when(queryService.getMyCreditProgress(semester)).thenReturn(expected);

        // When
        CreditProgressVO result = creditsService.getMyCreditProgress(semester);

        // Then
        assertNotNull(result);
        verify(queryService, times(1)).getMyCreditProgress(semester);
    }

    @Test
    @DisplayName("专业排名 - 委托给RankingService")
    void testGetRankInMajor() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";
        Integer expectedRank = 5;
        
        when(rankingService.getRankInMajor(studentId, semester)).thenReturn(expectedRank);

        // When
        Integer result = creditsService.getRankInMajor(studentId, semester);

        // Then
        assertEquals(expectedRank, result);
        verify(rankingService, times(1)).getRankInMajor(studentId, semester);
    }

    @Test
    @DisplayName("班级排名 - 委托给RankingService")
    void testGetRankInClass() {
        // Given
        Long studentId = 1L;
        String semester = "2025-1";
        Integer expectedRank = 3;
        
        when(rankingService.getRankInClass(studentId, semester)).thenReturn(expectedRank);

        // When
        Integer result = creditsService.getRankInClass(studentId, semester);

        // Then
        assertEquals(expectedRank, result);
        verify(rankingService, times(1)).getRankInClass(studentId, semester);
    }
}
