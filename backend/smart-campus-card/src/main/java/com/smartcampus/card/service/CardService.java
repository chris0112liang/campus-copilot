package com.smartcampus.card.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.card.dto.CardCreateDTO;
import com.smartcampus.card.dto.CardQueryDTO;
import com.smartcampus.card.dto.CardRechargeDTO;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.vo.CardStatisticsVO;
import com.smartcampus.card.vo.CardVO;

import java.math.BigDecimal;

/**
 * 一卡通服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 定义一卡通业务逻辑接口
 */
public interface CardService extends IService<Card> {

    /**
     * 分页查询一卡通
     */
    Page<CardVO> pageCard(CardQueryDTO queryDTO);

    /**
     * 根据ID获取一卡通详情
     */
    CardVO getCardById(Long id);

    /**
     * 根据卡号查询
     */
    CardVO getCardByNumber(String cardNumber);

    /**
     * 发卡
     */
    Long issueCard(CardCreateDTO createDTO);

    /**
     * 挂失
     */
    void reportLoss(Long id, String reason);

    /**
     * 解挂
     */
    void cancelLoss(Long id);

    /**
     * 冻结
     */
    void freeze(Long id, String reason);

    /**
     * 解冻
     */
    void unfreeze(Long id);

    /**
     * 注销
     */
    void cancel(Long id, String reason);

    /**
     * 补卡
     */
    Long replaceCard(Long oldCardId, String newCardNumber);

    /**
     * 充值
     */
    String recharge(Long id, CardRechargeDTO rechargeDTO);

    /**
     * 查询余额
     */
    BigDecimal getBalance(Long id);

    /**
     * 修改密码
     */
    void changePassword(Long id, String oldPassword, String newPassword);

    /**
     * 重置密码
     */
    void resetPassword(Long id);

    /**
     * 设置消费限额
     */
    void setLimit(Long id, BigDecimal dailyLimit, BigDecimal singleLimit);

    /**
     * 批量导入
     */
    Integer importCards(String fileId);

    /**
     * 导出
     */
    String exportCards(CardQueryDTO queryDTO);

    /**
     * 获取统计信息
     */
    CardStatisticsVO getStatistics();

    /**
     * 验证密码
     */
    boolean verifyPassword(String cardNumber, String password);

    /**
     * 更新余额（内部使用，带事务）
     */
    void updateBalance(Long id, BigDecimal amount, String transactionType);
}