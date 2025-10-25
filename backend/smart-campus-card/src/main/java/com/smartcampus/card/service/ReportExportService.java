package com.smartcampus.card.service;

import com.smartcampus.card.dto.ExportQueryDTO;
import com.smartcampus.card.vo.DailyReportVO;
import com.smartcampus.card.vo.MonthlyReportVO;
import com.smartcampus.card.vo.TransactionDetailVO;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;

/**
 * 报表导出服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供各类消费报表的生成和导出功能
 */
public interface ReportExportService {

    /**
     * 导出交易明细报表
     *
     * @param queryDTO 查询条件
     * @param response HTTP响应对象
     */
    void exportTransactionDetails(ExportQueryDTO queryDTO, HttpServletResponse response);

    /**
     * 导出日结算报表
     *
     * @param date 日期
     * @param merchantId 商户ID（null表示所有）
     * @param response HTTP响应对象
     */
    void exportDailyReport(LocalDate date, Long merchantId, HttpServletResponse response);

    /**
     * 导出月度报表
     *
     * @param year 年份
     * @param month 月份
     * @param response HTTP响应对象
     */
    void exportMonthlyReport(int year, int month, HttpServletResponse response);

    /**
     * 导出用户消费汇总
     *
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param response HTTP响应对象
     */
    void exportUserConsumptionSummary(Long userId, LocalDate startDate,
                                     LocalDate endDate, HttpServletResponse response);

    /**
     * 导出商户结算报表
     *
     * @param merchantId 商户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param response HTTP响应对象
     */
    void exportMerchantSettlement(Long merchantId, LocalDate startDate,
                                 LocalDate endDate, HttpServletResponse response);

    /**
     * 生成日报表数据
     *
     * @param date 日期
     * @return 日报表数据
     */
    DailyReportVO generateDailyReport(LocalDate date);

    /**
     * 生成月报表数据
     *
     * @param year 年份
     * @param month 月份
     * @return 月报表数据
     */
    MonthlyReportVO generateMonthlyReport(int year, int month);

    /**
     * 获取交易明细数据
     *
     * @param queryDTO 查询条件
     * @return 交易明细列表
     */
    List<TransactionDetailVO> getTransactionDetails(ExportQueryDTO queryDTO);

    /**
     * 导出充值统计报表
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param response HTTP响应对象
     */
    void exportRechargeStatistics(LocalDate startDate, LocalDate endDate,
                                 HttpServletResponse response);

    /**
     * 导出消费排行榜
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param topN 排行榜数量
     * @param response HTTP响应对象
     */
    void exportConsumptionRanking(LocalDate startDate, LocalDate endDate,
                                 int topN, HttpServletResponse response);

    /**
     * 导出异常交易报表
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param response HTTP响应对象
     */
    void exportAbnormalTransactions(LocalDate startDate, LocalDate endDate,
                                   HttpServletResponse response);

    /**
     * 生成并发送邮件报表
     *
     * @param type 报表类型：DAILY日报，WEEKLY周报，MONTHLY月报
     * @param email 接收邮箱
     * @return 是否成功
     */
    boolean sendReportByEmail(String type, String email);

    /**
     * 导出对账单
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param response HTTP响应对象
     */
    void exportReconciliation(LocalDate startDate, LocalDate endDate,
                            HttpServletResponse response);
}