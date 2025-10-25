package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.entity.CardRecharge;
import com.smartcampus.card.vo.RechargeStatisticsVO;
import com.smartcampus.card.vo.RechargeVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 充值记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 充值记录数据访问层接口
 */
@Mapper
public interface CardRechargeMapper extends BaseMapper<CardRecharge> {

    /**
     * 分页查询充值记录
     */
    Page<RechargeVO> selectRechargePage(Page<RechargeVO> page, @Param("queryDTO") Object queryDTO);

    /**
     * 根据充值单号查询
     */
    @Select("SELECT * FROM card_recharge WHERE recharge_no = #{rechargeNo} AND deleted = 0")
    CardRecharge selectByRechargeNo(@Param("rechargeNo") String rechargeNo);

    /**
     * 根据第三方单号查询
     */
    @Select("SELECT * FROM card_recharge WHERE third_party_no = #{thirdPartyNo} AND deleted = 0")
    CardRecharge selectByThirdPartyNo(@Param("thirdPartyNo") String thirdPartyNo);

    /**
     * 更新充值状态
     */
    @Update("UPDATE card_recharge SET status = #{status}, third_party_status = #{thirdPartyStatus}, " +
            "payment_time = #{paymentTime}, arrival_time = NOW(), update_time = NOW() " +
            "WHERE recharge_no = #{rechargeNo}")
    int updateRechargeStatus(@Param("rechargeNo") String rechargeNo,
                           @Param("status") String status,
                           @Param("thirdPartyStatus") String thirdPartyStatus,
                           @Param("paymentTime") java.time.LocalDateTime paymentTime);

    /**
     * 充值统计
     */
    RechargeStatisticsVO selectStatistics(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    /**
     * 充值排行榜
     */
    List<RechargeVO> selectRechargeRanking(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          @Param("limit") Integer limit);

    /**
     * 查询待处理的充值记录
     */
    @Select("SELECT * FROM card_recharge WHERE status = 'PENDING' " +
            "AND TIMESTAMPDIFF(MINUTE, recharge_time, NOW()) > 30 AND deleted = 0")
    List<CardRecharge> selectPendingRecharges();

    /**
     * 生成充值单号（获取今日最大序号）
     */
    @Select("SELECT COUNT(*) FROM card_recharge WHERE DATE(recharge_time) = CURDATE()")
    int selectTodayRechargeCount();

    /**
     * 查询个人充值记录
     */
    Page<RechargeVO> selectMyRecharges(Page<RechargeVO> page,
                                      @Param("cardId") Long cardId,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    /**
     * 批量查询充值记录
     */
    @Select("<script>" +
            "SELECT * FROM card_recharge WHERE card_number IN " +
            "<foreach collection='cardNumbers' item='cardNumber' open='(' separator=',' close=')'>" +
            "#{cardNumber}" +
            "</foreach>" +
            " AND deleted = 0" +
            "</script>")
    List<CardRecharge> selectByCardNumbers(@Param("cardNumbers") List<String> cardNumbers);

    /**
     * 月度充值统计
     */
    @Select("SELECT " +
            "DATE_FORMAT(recharge_time, '%Y-%m-%d') AS date, " +
            "COUNT(*) AS count, " +
            "SUM(amount) AS totalAmount, " +
            "SUM(bonus_amount) AS totalBonus " +
            "FROM card_recharge " +
            "WHERE DATE_FORMAT(recharge_time, '%Y-%m') = #{month} " +
            "AND status = 'SUCCESS' AND deleted = 0 " +
            "GROUP BY DATE(recharge_time) " +
            "ORDER BY date")
    List<RechargeStatisticsVO> selectMonthlyStatistics(@Param("month") String month);
}