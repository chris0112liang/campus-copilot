package com.smartcampus.card.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.card.entity.CardMerchant;
import com.smartcampus.card.vo.MerchantStatisticsVO;
import com.smartcampus.card.vo.MerchantVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

/**
 * 商户Mapper接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 商户数据访问层接口
 */
@Mapper
public interface CardMerchantMapper extends BaseMapper<CardMerchant> {

    /**
     * 分页查询商户
     */
    Page<MerchantVO> selectMerchantPage(Page<MerchantVO> page, @Param("queryDTO") Object queryDTO);

    /**
     * 根据商户编号查询
     */
    @Select("SELECT * FROM card_merchant WHERE merchant_code = #{merchantCode} AND deleted = 0")
    CardMerchant selectByMerchantCode(@Param("merchantCode") String merchantCode);

    /**
     * 按类型查询商户列表
     */
    @Select("SELECT * FROM card_merchant WHERE merchant_type = #{type} AND status = 'ACTIVE' AND deleted = 0")
    List<CardMerchant> selectByType(@Param("type") String type);

    /**
     * 查询所有活跃商户
     */
    @Select("SELECT * FROM card_merchant WHERE status = 'ACTIVE' AND deleted = 0")
    List<CardMerchant> selectActiveWerchants();

    /**
     * 更新商户状态
     */
    @Update("UPDATE card_merchant SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 商户营业额排行
     */
    List<MerchantStatisticsVO> selectMerchantRanking(@Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate,
                                                    @Param("limit") Integer limit);

    /**
     * 生成商户编号（获取最大编号）
     */
    @Select("SELECT MAX(merchant_code) FROM card_merchant WHERE merchant_type = #{type}")
    String selectMaxMerchantCode(@Param("type") String type);

    /**
     * 查询需要结算的商户
     */
    @Select("SELECT * FROM card_merchant WHERE settlement_cycle = #{cycle} " +
            "AND status = 'ACTIVE' AND deleted = 0")
    List<CardMerchant> selectMerchantsBySettlementCycle(@Param("cycle") String cycle);

    /**
     * 查询商户关联的终端设备
     */
    @Select("SELECT terminal_id FROM card_merchant_terminal " +
            "WHERE merchant_id = #{merchantId} AND deleted = 0")
    List<String> selectTerminalsByMerchantId(@Param("merchantId") Long merchantId);

    /**
     * 绑定终端设备（通过中间表）
     */
    int insertMerchantTerminal(@Param("merchantId") Long merchantId,
                             @Param("terminalId") String terminalId,
                             @Param("location") String location);

    /**
     * 解绑终端设备
     */
    @Update("UPDATE card_merchant_terminal SET deleted = 1 " +
            "WHERE merchant_id = #{merchantId} AND terminal_id = #{terminalId}")
    int deleteMerchantTerminal(@Param("merchantId") Long merchantId,
                             @Param("terminalId") String terminalId);

    /**
     * 统计商户数量
     */
    @Select("SELECT " +
            "COUNT(*) AS totalCount, " +
            "COUNT(CASE WHEN status = 'ACTIVE' THEN 1 END) AS activeCount, " +
            "COUNT(CASE WHEN merchant_type = 'CANTEEN' THEN 1 END) AS canteenCount, " +
            "COUNT(CASE WHEN merchant_type = 'SUPERMARKET' THEN 1 END) AS supermarketCount " +
            "FROM card_merchant WHERE deleted = 0")
    MerchantStatisticsVO selectMerchantStatistics();
}