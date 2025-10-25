package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.entity.CardReconciliation;
import com.smartcampus.card.vo.ReconciliationStatisticsVO;
import com.smartcampus.card.vo.ReconciliationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 对账记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 对账记录数据访问层接口，处理商户对账、结算相关数据操作
 */
@Mapper
public interface CardReconciliationMapper extends BaseMapper<CardReconciliation> {

    /**
     * 根据日期和商户查询对账记录
     */
    @Select("SELECT * FROM card_reconciliation WHERE reconciliation_date = #{date} " +
            "AND merchant_id = #{merchantId} AND deleted = 0")
    CardReconciliation selectByDateAndMerchant(@Param("date") LocalDate date,
                                              @Param("merchantId") Long merchantId);

    /**
     * 分页查询对账记录
     */
    Page<ReconciliationVO> selectReconciliationPage(Page<ReconciliationVO> page,
                                                   @Param("queryDTO") Object queryDTO);

    /**
     * 批量查询商户对账记录
     */
    @Select("SELECT * FROM card_reconciliation " +
            "WHERE reconciliation_date = #{date} " +
            "AND status = #{status} AND deleted = 0")
    List<CardReconciliation> selectByDateAndStatus(@Param("date") LocalDate date,
                                                  @Param("status") String status);

    /**
     * 更新对账状态
     */
    @Update("UPDATE card_reconciliation SET status = #{status}, " +
            "reconciliation_time = NOW(), update_time = NOW() " +
            "WHERE id = #{id}")
    int updateReconciliationStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 查询日期范围内的对账统计
     */
    @Select("SELECT " +
            "COUNT(*) AS totalCount, " +
            "SUM(total_amount) AS totalAmount, " +
            "SUM(settlement_amount) AS settlementAmount, " +
            "SUM(commission_amount) AS commissionAmount " +
            "FROM card_reconciliation " +
            "WHERE reconciliation_date BETWEEN #{startDate} AND #{endDate} " +
            "AND deleted = 0")
    ReconciliationStatisticsVO selectStatistics(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    /**
     * 查询商户月度对账汇总
     */
    @Select("SELECT " +
            "merchant_id, " +
            "merchant_name, " +
            "COUNT(*) AS days, " +
            "SUM(total_count) AS totalCount, " +
            "SUM(total_amount) AS totalAmount, " +
            "SUM(settlement_amount) AS settlementAmount, " +
            "SUM(commission_amount) AS commissionAmount " +
            "FROM card_reconciliation " +
            "WHERE DATE_FORMAT(reconciliation_date, '%Y-%m') = #{month} " +
            "AND deleted = 0 " +
            "GROUP BY merchant_id, merchant_name")
    List<Map<String, Object>> selectMonthlyMerchantSummary(@Param("month") String month);

    /**
     * 查询待审核的对账记录
     */
    @Select("SELECT * FROM card_reconciliation " +
            "WHERE status = 'PENDING' " +
            "AND reconciliation_date <= DATE_SUB(CURDATE(), INTERVAL 1 DAY) " +
            "AND deleted = 0")
    List<CardReconciliation> selectPendingReconciliations();

    /**
     * 查询异常对账记录
     */
    @Select("SELECT * FROM card_reconciliation " +
            "WHERE status = 'EXCEPTION' " +
            "AND reconciliation_date BETWEEN #{startDate} AND #{endDate} " +
            "AND deleted = 0 " +
            "ORDER BY reconciliation_date DESC")
    List<CardReconciliation> selectExceptionReconciliations(@Param("startDate") LocalDate startDate,
                                                          @Param("endDate") LocalDate endDate);

    /**
     * 商户对账排行榜
     */
    @Select("SELECT " +
            "merchant_id, " +
            "merchant_name, " +
            "SUM(total_amount) AS totalAmount, " +
            "SUM(settlement_amount) AS settlementAmount " +
            "FROM card_reconciliation " +
            "WHERE reconciliation_date BETWEEN #{startDate} AND #{endDate} " +
            "AND status = 'COMPLETED' " +
            "AND deleted = 0 " +
            "GROUP BY merchant_id, merchant_name " +
            "ORDER BY totalAmount DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectMerchantRanking(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate,
                                                   @Param("limit") Integer limit);

    /**
     * 更新结算金额
     */
    @Update("UPDATE card_reconciliation SET " +
            "settlement_amount = #{settlementAmount}, " +
            "commission_amount = #{commissionAmount}, " +
            "update_time = NOW() " +
            "WHERE id = #{id}")
    int updateSettlementAmount(@Param("id") Long id,
                              @Param("settlementAmount") BigDecimal settlementAmount,
                              @Param("commissionAmount") BigDecimal commissionAmount);

    /**
     * 批量创建对账记录
     */
    int insertBatch(@Param("list") List<CardReconciliation> reconciliations);
}