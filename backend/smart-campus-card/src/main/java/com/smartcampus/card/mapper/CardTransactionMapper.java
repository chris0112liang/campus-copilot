package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.vo.TransactionStatisticsVO;
import com.smartcampus.card.vo.TransactionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

/**
 * 交易记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 交易记录数据访问层接口
 */
@Mapper
public interface CardTransactionMapper extends BaseMapper<CardTransaction> {

    /**
     * 分页查询交易记录
     */
    Page<TransactionVO> selectTransactionPage(Page<TransactionVO> page, @Param("queryDTO") Object queryDTO);

    /**
     * 根据交易单号查询
     */
    @Select("SELECT * FROM card_transaction WHERE transaction_no = #{transactionNo} AND deleted = 0")
    CardTransaction selectByTransactionNo(@Param("transactionNo") String transactionNo);

    /**
     * 查询今日消费总额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM card_transaction " +
            "WHERE card_id = #{cardId} AND transaction_type = 'CONSUME' " +
            "AND CAST(transaction_time AS DATE) = CURRENT_DATE AND status = 'SUCCESS' AND deleted = 0")
    BigDecimal selectTodayConsumptionAmount(@Param("cardId") Long cardId);

    /**
     * 今日统计
     */
    @Select("SELECT " +
            "COUNT(*) AS totalCount, " +
            "COALESCE(SUM(amount), 0) AS totalAmount, " +
            "COUNT(DISTINCT card_id) AS cardCount, " +
            "COUNT(DISTINCT merchant_id) AS merchantCount " +
            "FROM card_transaction " +
            "WHERE CAST(transaction_time AS DATE) = CURRENT_DATE AND status = 'SUCCESS' AND deleted = 0")
    TransactionStatisticsVO selectTodayStatistics();

    /**
     * 消费排行榜
     */
    List<TransactionVO> selectConsumptionRanking(@Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate,
                                                @Param("limit") Integer limit);

    /**
     * 商户交易统计
     */
    TransactionStatisticsVO selectMerchantStatistics(@Param("merchantId") Long merchantId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    /**
     * 更新对账状态
     */
    @Update("UPDATE card_transaction SET reconciliation_status = #{status}, " +
            "reconciliation_time = CURRENT_TIMESTAMP, update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id}")
    int updateReconciliationStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 批量更新对账状态
     */
    @Update("<script>" +
            "UPDATE card_transaction SET reconciliation_status = #{status}, " +
            "reconciliation_time = CURRENT_TIMESTAMP, update_time = CURRENT_TIMESTAMP " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateReconciliationStatus(@Param("ids") List<Long> ids, @Param("status") Integer status);

    /**
     * 查询待对账记录
     */
    @Select("SELECT * FROM card_transaction " +
            "WHERE CAST(transaction_time AS DATE) = #{date} " +
            "AND reconciliation_status = 0 " +
            "AND status = 'SUCCESS' " +
            "AND deleted = 0")
    List<CardTransaction> selectUnreconciledTransactions(@Param("date") LocalDate date);

    /**
     * 生成交易单号（获取今日最大序号）
     */
    @Select("SELECT COUNT(*) FROM card_transaction WHERE CAST(transaction_time AS DATE) = CURRENT_DATE")
    int selectTodayTransactionCount();

    /**
     * 月度统计
     */
    TransactionStatisticsVO selectMonthlyStatistics(@Param("cardId") Long cardId,
                                                   @Param("year") Integer year,
                                                   @Param("month") Integer month);

    /**
     * 分页查询用于导出（流式处理，使用Consumer回调避免内存溢出）
     *
     * @param offset   偏移量
     * @param limit    每页大小
     * @param consumer 消费者回调函数
     */
    void selectByPageForExport(@Param("offset") Long offset,
                              @Param("limit") Integer limit,
                              Consumer<List<CardTransaction>> consumer);

    /**
     * 分页查询交易记录（按时间范围）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param offset    偏移量
     * @param limit     每页大小
     * @return 交易记录列表
     */
    @Select("SELECT * FROM card_transaction " +
            "WHERE transaction_time >= #{startDate} AND transaction_time <= #{endDate} " +
            "AND deleted = 0 " +
            "ORDER BY transaction_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<CardTransaction> selectByPageWithDateRange(@Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate,
                                                    @Param("offset") Long offset,
                                                    @Param("limit") Integer limit);
}