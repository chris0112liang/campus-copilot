package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.ConsumeDTO;
import com.smartcampus.card.dto.TransactionQueryDTO;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.vo.TransactionStatisticsVO;
import com.smartcampus.card.vo.TransactionVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 交易记录服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义交易记录业务逻辑接口
 */
public interface CardTransactionService extends IService<CardTransaction> {

    /**
     * 分页查询交易记录
     */
    Page<TransactionVO> pageTransaction(TransactionQueryDTO queryDTO);

    /**
     * 根据ID获取交易详情
     */
    TransactionVO getTransactionById(Long id);

    /**
     * 根据交易单号查询
     */
    TransactionVO getByTransactionNo(String transactionNo);

    /**
     * 消费
     */
    String consume(ConsumeDTO consumeDTO);

    /**
     * 扫码消费
     */
    String consumeByQrCode(String cardNumber, String qrCode);

    /**
     * 退款
     */
    String refund(Long id, String reason);

    /**
     * 撤销交易
     */
    void reverse(Long id, String reason);

    /**
     * 查询个人交易记录
     */
    Page<TransactionVO> getMyTransactions(Integer pageNum, Integer pageSize,
                                         String type, LocalDate startDate, LocalDate endDate);

    /**
     * 今日消费统计
     */
    TransactionStatisticsVO getTodayStatistics();

    /**
     * 消费排行榜
     */
    List<TransactionVO> getConsumptionRanking(String period, Integer limit);

    /**
     * 对账
     */
    Integer reconcile(LocalDate date, Long merchantId);

    /**
     * 生成对账单
     */
    String generateStatement(LocalDate startDate, LocalDate endDate, Long merchantId);

    /**
     * 导出交易记录
     */
    String exportTransactions(TransactionQueryDTO queryDTO);

    /**
     * 创建交易记录（内部使用）
     */
    CardTransaction createTransaction(CardTransaction transaction);

    /**
     * 获取今日消费总额
     */
    java.math.BigDecimal getTodayConsumptionAmount(Long cardId);

    /**
     * 获取月度消费统计
     */
    TransactionStatisticsVO getMonthlyStatistics(Long cardId, String month);
    
    /**
     * 获取指定日期的交易记录
     */
    List<CardTransaction> getTransactionsByDate(Long cardId, LocalDate date);
}