package com.smartcampus.hr.controller;
import com.smartcampus.hr.BaseTest;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.hr.service.SalaryService;
import com.smartcampus.hr.vo.SalaryStatisticsVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * 薪资管理Controller测试
 *
 * @author BaSui
 * @date 2025-10-19
 */
@DisplayName("薪资管理Controller测试")
class SalaryControllerTest extends BaseTest {

    @Mock
    private SalaryService salaryService;

    @InjectMocks
    private SalaryController controller;

    private SalaryStatisticsVO mockStatistics;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 准备测试数据
        mockStatistics = SalaryStatisticsVO.builder()
                .year(2025)
                .month(1)
                .totalCount(100L)
                .paidCount(80L)
                .unpaidCount(20L)
                .totalSalary(new BigDecimal("800000.00"))
                .averageSalary(new BigDecimal("8000.00"))
                .maxSalary(new BigDecimal("15000.00"))
                .minSalary(new BigDecimal("5000.00"))
                .build();
    }

    @Test
    @DisplayName("薪资统计 - 按年月统计成功")
    void testGetStatistics_WithMonth_Success() {
        // Given
        when(salaryService.getStatistics(2025, 1)).thenReturn(mockStatistics);

        // When
        ApiResult<SalaryStatisticsVO> result = controller.getStatistics(2025, 1);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getYear()).isEqualTo(2025);
        assertThat(result.getData().getMonth()).isEqualTo(1);
        assertThat(result.getData().getTotalCount()).isEqualTo(100L);
        assertThat(result.getData().getPaidCount()).isEqualTo(80L);
        assertThat(result.getData().getUnpaidCount()).isEqualTo(20L);
        assertThat(result.getData().getTotalSalary()).isEqualByComparingTo("800000.00");
        assertThat(result.getData().getAverageSalary()).isEqualByComparingTo("8000.00");
        assertThat(result.getData().getMaxSalary()).isEqualByComparingTo("15000.00");
        assertThat(result.getData().getMinSalary()).isEqualByComparingTo("5000.00");

        verify(salaryService, times(1)).getStatistics(2025, 1);
    }

    @Test
    @DisplayName("薪资统计 - 按年统计成功")
    void testGetStatistics_WithoutMonth_Success() {
        // Given
        SalaryStatisticsVO yearlyStats = SalaryStatisticsVO.builder()
                .year(2025)
                .month(null)
                .totalCount(1200L)
                .paidCount(1000L)
                .unpaidCount(200L)
                .totalSalary(new BigDecimal("9600000.00"))
                .averageSalary(new BigDecimal("8000.00"))
                .maxSalary(new BigDecimal("18000.00"))
                .minSalary(new BigDecimal("5000.00"))
                .build();
        
        when(salaryService.getStatistics(2025, null)).thenReturn(yearlyStats);

        // When
        ApiResult<SalaryStatisticsVO> result = controller.getStatistics(2025, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getYear()).isEqualTo(2025);
        assertThat(result.getData().getMonth()).isNull();
        assertThat(result.getData().getTotalCount()).isEqualTo(1200L);

        verify(salaryService, times(1)).getStatistics(2025, null);
    }

    @Test
    @DisplayName("薪资统计 - 空数据返回零值")
    void testGetStatistics_EmptyData() {
        // Given
        SalaryStatisticsVO emptyStats = SalaryStatisticsVO.builder()
                .year(2025)
                .month(12)
                .totalCount(0L)
                .paidCount(0L)
                .unpaidCount(0L)
                .totalSalary(BigDecimal.ZERO)
                .averageSalary(BigDecimal.ZERO)
                .maxSalary(BigDecimal.ZERO)
                .minSalary(BigDecimal.ZERO)
                .build();
        
        when(salaryService.getStatistics(2025, 12)).thenReturn(emptyStats);

        // When
        ApiResult<SalaryStatisticsVO> result = controller.getStatistics(2025, 12);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotalCount()).isEqualTo(0L);
        assertThat(result.getData().getTotalSalary()).isEqualByComparingTo("0");

        verify(salaryService, times(1)).getStatistics(2025, 12);
    }

    @Test
    @DisplayName("薪资统计 - 验证数据一致性")
    void testGetStatistics_DataConsistency() {
        // Given
        when(salaryService.getStatistics(2025, 1)).thenReturn(mockStatistics);

        // When
        ApiResult<SalaryStatisticsVO> result = controller.getStatistics(2025, 1);

        // Then
        assertThat(result.getData()).isNotNull();
        // 验证已发放 + 待发放 = 总人数
        assertThat(result.getData().getPaidCount() + result.getData().getUnpaidCount())
                .isEqualTo(result.getData().getTotalCount());
        
        verify(salaryService, times(1)).getStatistics(2025, 1);
    }
}
