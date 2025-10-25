package com.smartcampus.finance.service;

import com.smartcampus.finance.dto.*;

import java.time.LocalDate;

/**
 * 财务报表服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface FinanceReportService {

    /**
     * 生成收入报表
     *
     * @param academicYear 学年（可选）
     * @param semester 学期（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 收入报表
     */
    IncomeReportDTO generateIncomeReport(String academicYear, Integer semester,
                                         LocalDate startDate, LocalDate endDate);

    /**
     * 生成支出报表
     *
     * @param academicYear 学年（可选）
     * @param semester 学期（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 支出报表
     */
    ExpenseReportDTO generateExpenseReport(String academicYear, Integer semester,
                                           LocalDate startDate, LocalDate endDate);

    /**
     * 生成现金流报表
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 现金流报表
     */
    CashFlowReportDTO generateCashFlowReport(LocalDate startDate, LocalDate endDate);

    /**
     * 生成综合财务报表
     *
     * @param academicYear 学年
     * @param semester 学期
     * @return 综合财务报表
     */
    FinanceReportDTO generateFinanceReport(String academicYear, Integer semester);

    /**
     * 导出收入报表为Excel
     *
     * @param academicYear 学年
     * @param semester 学期
     * @return Excel文件字节数组
     */
    byte[] exportIncomeReportToExcel(String academicYear, Integer semester);

    /**
     * 导出现金流报表为PDF
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return PDF文件字节数组
     */
    byte[] exportCashFlowReportToPdf(LocalDate startDate, LocalDate endDate);
}
