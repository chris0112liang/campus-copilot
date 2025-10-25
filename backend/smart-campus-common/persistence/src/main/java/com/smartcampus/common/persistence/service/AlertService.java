package com.smartcampus.common.persistence.service;

import com.smartcampus.common.model.entity.monitor.AlertLog;

import java.util.List;

/**
 * 告警服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface AlertService {

    /**
     * 检查慢SQL是否需要告警
     *
     * @param executionTime 执行时长(ms)
     * @return 是否需要告警
     */
    boolean checkSlowSqlAlert(Integer executionTime);

    /**
     * 检查慢API是否需要告警
     *
     * @param executionTime 执行时长(ms)
     * @return 是否需要告警
     */
    boolean checkSlowApiAlert(Integer executionTime);

    /**
     * 发送告警
     *
     * @param ruleId       规则ID
     * @param alertLevel   告警级别
     * @param alertTitle   告警标题
     * @param alertContent 告警内容
     */
    void sendAlert(Long ruleId, String alertLevel, String alertTitle, String alertContent);

    /**
     * 判断是否应该发送告警（考虑频率限制）
     *
     * @param ruleKey 规则键
     * @return 是否应该发送
     */
    boolean shouldSendAlert(String ruleKey);

    /**
     * 检查告警是否已恢复
     *
     * @param ruleKey 规则键
     * @return 是否已恢复
     */
    boolean checkRecovery(String ruleKey);

    /**
     * 查询最近的告警记录
     *
     * @param limit 数量限制
     * @return 告警记录列表
     */
    List<AlertLog> findRecentAlerts(Integer limit);
}
