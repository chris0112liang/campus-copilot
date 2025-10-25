package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.dto.FinanceReportDTO;
import com.smartcampus.finance.dto.IncomeReportDTO;
import com.smartcampus.finance.dto.ExpenseReportDTO;
import com.smartcampus.finance.dto.CashFlowReportDTO;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.RefundMapper;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 财务报表服务测试类
 * TDD开发 - 测试优先
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("财务报表服务测试")
class FinanceReportServiceImplTest extends BaseTest {

    @InjectMocks
    private FinanceReportServiceImpl financeReportService;

    @Mock
    private PaymentRecordMapper paymentRecordMapper;

    @Mock
    private RefundMapper refundMapper;

    @Mock
    private StudentFeeMapper studentFeeMapper;

    // ========== 收入报表测试 ==========

    @Test
    @DisplayName("生成收入报表-按学年学期")
    void testGenerateIncomeReport_ByAcademicYear() {
        // Given
        String academicYear = "2024-2025";
        Integer semester = 1;

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        IncomeReportDTO report = financeReportService.generateIncomeReport(academicYear, semester, null, null);

        // Then
        assertThat(report).isNotNull();
        assertThat(report.getAcademicYear()).isEqualTo(academicYear);
        assertThat(report.getSemester()).isEqualTo(semester);
    }

    @Test
    @DisplayName("生成收入报表-按日期范围")
    void testGenerateIncomeReport_ByDateRange() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 9, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        IncomeReportDTO report = financeReportService.generateIncomeReport(null, null, startDate, endDate);

        // Then
        assertThat(report).isNotNull();
        assertThat(report.getStartDate()).isEqualTo(startDate);
        assertThat(report.getEndDate()).isEqualTo(endDate);
    }

    @Test
    @DisplayName("收入报表-统计学费收入")
    void testIncomeReport_TuitionIncome() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        IncomeReportDTO report = financeReportService.generateIncomeReport("2024-2025", 1, null, null);

        // Then
        assertThat(report.getTuitionIncome()).isNotNull();
        assertThat(report.getTuitionIncome()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("收入报表-统计住宿费收入")
    void testIncomeReport_AccommodationIncome() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        IncomeReportDTO report = financeReportService.generateIncomeReport("2024-2025", 1, null, null);

        // Then
        assertThat(report.getAccommodationIncome()).isNotNull();
    }

    @Test
    @DisplayName("收入报表-计算总收入")
    void testIncomeReport_TotalIncome() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        IncomeReportDTO report = financeReportService.generateIncomeReport("2024-2025", 1, null, null);

        // Then
        assertThat(report.getTotalIncome()).isNotNull();
        assertThat(report.getTotalIncome()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    // ========== 支出报表测试 ==========

    @Test
    @DisplayName("生成支出报表-按学年学期")
    void testGenerateExpenseReport_ByAcademicYear() {
        // Given
        String academicYear = "2024-2025";
        Integer semester = 1;

        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        ExpenseReportDTO report = financeReportService.generateExpenseReport(academicYear, semester, null, null);

        // Then
        assertThat(report).isNotNull();
        assertThat(report.getAcademicYear()).isEqualTo(academicYear);
    }

    @Test
    @DisplayName("支出报表-统计退费支出")
    void testExpenseReport_RefundExpense() {
        // Given
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        ExpenseReportDTO report = financeReportService.generateExpenseReport("2024-2025", 1, null, null);

        // Then
        assertThat(report.getRefundExpense()).isNotNull();
        assertThat(report.getRefundExpense()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("支出报表-按退费原因分类统计")
    void testExpenseReport_RefundByReason() {
        // Given
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        ExpenseReportDTO report = financeReportService.generateExpenseReport("2024-2025", 1, null, null);

        // Then: 无退费数据时，应返回空Map（非null）
        assertThat(report.getRefundByReason()).isNotNull();
        assertThat(report.getRefundByReason()).isEmpty();
    }

    // ========== 现金流报表测试 ==========

    @Test
    @DisplayName("生成现金流报表-按月份")
    void testGenerateCashFlowReport_Monthly() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        CashFlowReportDTO report = financeReportService.generateCashFlowReport(startDate, endDate);

        // Then
        assertThat(report).isNotNull();
        assertThat(report.getMonthlyData()).isNotNull();
    }

    @Test
    @DisplayName("现金流报表-计算期初余额")
    void testCashFlowReport_OpeningBalance() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        CashFlowReportDTO report = financeReportService.generateCashFlowReport(startDate, endDate);

        // Then
        assertThat(report.getOpeningBalance()).isNotNull();
    }

    @Test
    @DisplayName("现金流报表-计算期末余额")
    void testCashFlowReport_ClosingBalance() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        CashFlowReportDTO report = financeReportService.generateCashFlowReport(startDate, endDate);

        // Then
        assertThat(report.getClosingBalance()).isNotNull();
        // 期末余额 = 期初余额 + 收入 - 支出
    }

    @Test
    @DisplayName("现金流报表-净流入计算正确")
    void testCashFlowReport_NetCashFlow() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        CashFlowReportDTO report = financeReportService.generateCashFlowReport(startDate, endDate);

        // Then
        BigDecimal netCashFlow = report.getTotalInflow().subtract(report.getTotalOutflow());
        assertThat(report.getNetCashFlow()).isEqualByComparingTo(netCashFlow);
    }

    // ========== 综合财务报表测试 ==========

    @Test
    @DisplayName("生成综合财务报表")
    void testGenerateFinanceReport() {
        // Given
        String academicYear = "2024-2025";
        Integer semester = 1;

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());
        when(studentFeeMapper.selectList(any())).thenReturn(List.of());

        // When
        FinanceReportDTO report = financeReportService.generateFinanceReport(academicYear, semester);

        // Then
        assertThat(report).isNotNull();
        assertThat(report.getIncomeReport()).isNotNull();
        assertThat(report.getExpenseReport()).isNotNull();
        assertThat(report.getCashFlowReport()).isNotNull();
    }

    @Test
    @DisplayName("综合报表-计算收支平衡")
    void testFinanceReport_Balance() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());
        when(studentFeeMapper.selectList(any())).thenReturn(List.of());

        // When
        FinanceReportDTO report = financeReportService.generateFinanceReport("2024-2025", 1);

        // Then
        BigDecimal balance = report.getIncomeReport().getTotalIncome()
                .subtract(report.getExpenseReport().getTotalExpense());
        assertThat(report.getBalance()).isEqualByComparingTo(balance);
    }

    @Test
    @DisplayName("综合报表-计算欠费统计")
    void testFinanceReport_UnpaidStatistics() {
        // Given
        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());
        when(studentFeeMapper.selectList(any())).thenReturn(List.of());

        // When
        FinanceReportDTO report = financeReportService.generateFinanceReport("2024-2025", 1);

        // Then
        assertThat(report.getTotalUnpaidAmount()).isNotNull();
        assertThat(report.getUnpaidStudentCount()).isNotNull();
    }

    @Test
    @DisplayName("导出收入报表为Excel")
    void testExportIncomeReportToExcel() {
        // Given
        String academicYear = "2024-2025";
        Integer semester = 1;

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());

        // When
        byte[] excelData = financeReportService.exportIncomeReportToExcel(academicYear, semester);

        // Then
        assertThat(excelData).isNotNull();
        assertThat(excelData.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("导出现金流报表为PDF")
    void testExportCashFlowReportToPdf() {
        // Given
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate endDate = LocalDate.of(2024, 12, 31);

        when(paymentRecordMapper.selectList(any())).thenReturn(List.of());
        when(refundMapper.selectList(any())).thenReturn(List.of());

        // When
        byte[] pdfData = financeReportService.exportCashFlowReportToPdf(startDate, endDate);

        // Then
        assertThat(pdfData).isNotNull();
        assertThat(pdfData.length).isGreaterThan(0);
    }
}
