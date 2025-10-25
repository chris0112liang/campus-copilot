package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.ConsumeDTO;
import com.smartcampus.card.dto.TransactionQueryDTO;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.vo.TransactionVO;
import com.smartcampus.card.vo.TransactionStatisticsVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 一卡通交易服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供交易相关的业务逻辑接口，包括消费、查询、统计等功能
 */
public interface TransactionService extends IService<CardTransaction> {

    /**
     * 消费扣款
     *
     * @param consumeDTO 消费信息
     * @return 交易流水号
     */
    String consume(ConsumeDTO consumeDTO);

    /**
     * 分页查询交易记录
     *
     * @param queryDTO 查询条件
     * @return 交易记录分页数据
     */
    Page<TransactionVO> pageTransaction(TransactionQueryDTO queryDTO);

    /**
     * 获取交易详情
     *
     * @param transactionNo 交易流水号
     * @return 交易详情
     */
    TransactionVO getByTransactionNo(String transactionNo);

    /**
     * 获取用户交易记录
     *
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 交易记录列表
     */
    List<TransactionVO> getUserTransactions(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取今日交易统计
     *
     * @param cardId 卡片ID（为null则统计所有）
     * @return 统计数据
     */
    TransactionStatisticsVO getTodayStatistics(Long cardId);

    /**
     * 获取月度交易统计
     *
     * @param cardId 卡片ID
     * @param year 年份
     * @param month 月份
     * @return 统计数据
     */
    TransactionStatisticsVO getMonthlyStatistics(Long cardId, int year, int month);

    /**
     * 交易退款
     *
     * @param transactionNo 原交易流水号
     * @param amount 退款金额（null表示全额退款）
     * @param reason 退款原因
     * @return 退款交易流水号
     */
    String refund(String transactionNo, BigDecimal amount, String reason);

    /**
     * 交易冲正
     *
     * @param transactionNo 交易流水号
     * @param reason 冲正原因
     * @return 是否成功
     */
    boolean reverse(String transactionNo, String reason);

    /**
     * 检查消费限额
     *
     * @param cardId 卡片ID
     * @param amount 消费金额
     * @return 是否允许消费
     */
    boolean checkConsumptionLimit(Long cardId, BigDecimal amount);

    /**
     * 获取商户交易汇总
     *
     * @param merchantId 商户ID
     * @param date 日期
     * @return 汇总数据
     */
    TransactionStatisticsVO getMerchantSummary(Long merchantId, LocalDate date);
}