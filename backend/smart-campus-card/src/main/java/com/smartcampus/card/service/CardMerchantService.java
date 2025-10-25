package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.MerchantCreateDTO;
import com.smartcampus.card.dto.MerchantQueryDTO;
import com.smartcampus.card.dto.MerchantUpdateDTO;
import com.smartcampus.card.entity.CardMerchant;
import com.smartcampus.card.vo.MerchantStatisticsVO;
import com.smartcampus.card.vo.MerchantVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 商户服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义商户管理业务逻辑接口
 */
public interface CardMerchantService extends IService<CardMerchant> {

    /**
     * 分页查询商户
     */
    Page<MerchantVO> pageMerchant(MerchantQueryDTO queryDTO);

    /**
     * 根据ID获取商户详情
     */
    MerchantVO getMerchantById(Long id);

    /**
     * 根据商户编号查询
     */
    MerchantVO getByMerchantCode(String merchantCode);

    /**
     * 获取所有商户列表
     */
    List<MerchantVO> getAllMerchants();

    /**
     * 按类型获取商户列表
     */
    List<MerchantVO> getMerchantsByType(String type);

    /**
     * 创建商户
     */
    Long createMerchant(MerchantCreateDTO createDTO);

    /**
     * 更新商户信息
     */
    void updateMerchant(Long id, MerchantUpdateDTO updateDTO);

    /**
     * 启用商户
     */
    void enableMerchant(Long id);

    /**
     * 停用商户
     */
    void disableMerchant(Long id, String reason);

    /**
     * 删除商户
     */
    void deleteMerchant(Long id);

    /**
     * 商户结算
     */
    String settleMerchant(Long id, LocalDate startDate, LocalDate endDate);

    /**
     * 批量结算
     */
    Integer batchSettle(LocalDate date);

    /**
     * 商户交易统计
     */
    MerchantStatisticsVO getMerchantStatistics(Long id, LocalDate startDate, LocalDate endDate);

    /**
     * 商户营业额排行
     */
    List<MerchantStatisticsVO> getMerchantRanking(String period, Integer limit);

    /**
     * 绑定终端设备
     */
    void bindTerminal(Long merchantId, String terminalId, String location);

    /**
     * 解绑终端设备
     */
    void unbindTerminal(Long merchantId, String terminalId);

    /**
     * 导出商户列表
     */
    String exportMerchants(MerchantQueryDTO queryDTO);

    /**
     * 生成商户编号
     */
    String generateMerchantCode(String type);

    /**
     * 设置商户结算费率
     */
    void setSettlementRate(Long merchantId, BigDecimal rate);

    /**
     * 验证商户状态
     */
    boolean validateMerchantStatus(Long merchantId);
}
