package com.smartcampus.card.service;

import com.smartcampus.card.entity.CardTransaction;
import com.smartcampus.card.vo.AnomalyAlertVO;
import com.smartcampus.card.vo.AnomalyReportVO;
import com.smartcampus.card.vo.AnomalyRuleVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常交易检测服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 提供交易异常检测、告警、分析等功能
 */
public interface AnomalyDetectionService {

    /**
     * 实时检测交易异常
     *
     * @param transaction 交易记录
     * @return 异常告警列表
     */
    List<AnomalyAlertVO> detectTransaction(CardTransaction transaction);

    /**
     * 批量检测历史交易
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常报告
     */
    AnomalyReportVO batchDetect(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 检测频繁交易
     *
     * @param cardId 卡片ID
     * @param minutes 时间窗口（分钟）
     * @param threshold 阈值（交易次数）
     * @return 是否异常
     */
    boolean detectFrequentTransactions(Long cardId, int minutes, int threshold);

    /**
     * 检测大额交易
     *
     * @param transaction 交易记录
     * @return 是否异常
     */
    boolean detectLargeTransaction(CardTransaction transaction);

    /**
     * 检测异地交易
     *
     * @param cardId 卡片ID
     * @param currentLocation 当前位置
     * @param timeWindow 时间窗口（分钟）
     * @return 是否异常
     */
    boolean detectRemoteTransaction(Long cardId, String currentLocation, int timeWindow);

    /**
     * 检测深夜交易
     *
     * @param transaction 交易记录
     * @return 是否异常
     */
    boolean detectMidnightTransaction(CardTransaction transaction);

    /**
     * 检测重复交易
     *
     * @param transaction 交易记录
     * @param seconds 时间窗口（秒）
     * @return 是否异常
     */
    boolean detectDuplicateTransaction(CardTransaction transaction, int seconds);

    /**
     * 检测余额异常
     *
     * @param cardId 卡片ID
     * @return 是否异常
     */
    boolean detectBalanceAnomaly(Long cardId);

    /**
     * 获取异常规则列表
     *
     * @return 规则列表
     */
    List<AnomalyRuleVO> getAnomalyRules();

    /**
     * 更新异常规则
     *
     * @param ruleId 规则ID
     * @param rule 规则内容
     * @return 是否成功
     */
    boolean updateAnomalyRule(Long ruleId, AnomalyRuleVO rule);

    /**
     * 添加异常规则
     *
     * @param rule 规则内容
     * @return 规则ID
     */
    Long addAnomalyRule(AnomalyRuleVO rule);

    /**
     * 删除异常规则
     *
     * @param ruleId 规则ID
     * @return 是否成功
     */
    boolean deleteAnomalyRule(Long ruleId);

    /**
     * 获取异常告警列表
     *
     * @param cardId 卡片ID（null表示所有）
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 告警列表
     */
    List<AnomalyAlertVO> getAnomalyAlerts(Long cardId, LocalDateTime startTime,
                                         LocalDateTime endTime);

    /**
     * 处理异常告警
     *
     * @param alertId 告警ID
     * @param action 处理动作：IGNORE忽略，BLOCK冻结卡片，NOTIFY通知
     * @param remark 备注
     * @return 是否成功
     */
    boolean handleAnomalyAlert(Long alertId, String action, String remark);

    /**
     * 生成异常分析报告
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分析报告
     */
    AnomalyReportVO generateAnomalyReport(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取高风险卡片列表
     *
     * @param limit 数量限制
     * @return 高风险卡片列表
     */
    List<Long> getHighRiskCards(int limit);

    /**
     * 计算卡片风险分数
     *
     * @param cardId 卡片ID
     * @return 风险分数（0-100）
     */
    int calculateRiskScore(Long cardId);

    /**
     * 自动冻结异常卡片
     *
     * @param cardId 卡片ID
     * @param reason 冻结原因
     * @return 是否成功
     */
    boolean autoFreezeCard(Long cardId, String reason);

    /**
     * 发送异常告警通知
     *
     * @param alert 告警信息
     * @param notifyType 通知类型：SMS短信，EMAIL邮件，PUSH推送
     * @return 是否成功
     */
    boolean sendAnomalyNotification(AnomalyAlertVO alert, String notifyType);
}