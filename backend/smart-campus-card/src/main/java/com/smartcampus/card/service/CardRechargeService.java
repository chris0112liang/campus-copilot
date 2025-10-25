package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.OnlineRechargeDTO;
import com.smartcampus.card.dto.RechargeQueryDTO;
import com.smartcampus.card.entity.CardRecharge;
import com.smartcampus.card.vo.RechargeStatisticsVO;
import com.smartcampus.card.vo.RechargeVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 充值服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义充值业务逻辑接口
 */
public interface CardRechargeService extends IService<CardRecharge> {

    /**
     * 分页查询充值记录
     */
    Page<RechargeVO> pageRecharge(RechargeQueryDTO queryDTO);

    /**
     * 根据ID获取充值详情
     */
    RechargeVO getRechargeById(Long id);

    /**
     * 根据充值单号查询
     */
    RechargeVO getByRechargeNo(String rechargeNo);

    /**
     * 支付宝充值
     */
    Map<String, String> rechargeByAlipay(OnlineRechargeDTO rechargeDTO);

    /**
     * 微信充值
     */
    Map<String, String> rechargeByWechat(OnlineRechargeDTO rechargeDTO);

    /**
     * 处理支付宝回调
     */
    String handleAlipayCallback(Map<String, String> params);

    /**
     * 处理微信回调
     */
    Map<String, String> handleWechatCallback(Map<String, Object> params);

    /**
     * 查询充值状态
     */
    String getRechargeStatus(String rechargeNo);

    /**
     * 批量充值
     */
    Integer batchRecharge(String fileId, BigDecimal amount, String remark);

    /**
     * 充值退款
     */
    String refund(Long id, String reason);

    /**
     * 查询个人充值记录
     */
    Page<RechargeVO> getMyRecharges(Integer pageNum, Integer pageSize,
                                   LocalDate startDate, LocalDate endDate);

    /**
     * 充值统计
     */
    RechargeStatisticsVO getStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * 充值排行榜
     */
    List<RechargeVO> getRechargeRanking(String period, Integer limit);

    /**
     * 获取充值赠送规则
     */
    List<Map<String, Object>> getBonusRules();

    /**
     * 设置充值赠送规则
     */
    void setBonusRules(List<Map<String, Object>> rules);

    /**
     * 导出充值记录
     */
    String exportRecharges(RechargeQueryDTO queryDTO);

    /**
     * 创建充值记录（内部使用）
     */
    CardRecharge createRecharge(CardRecharge recharge);

    /**
     * 计算赠送金额
     */
    BigDecimal calculateBonus(BigDecimal amount);
}