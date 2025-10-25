package com.smartcampus.common.persistence.service;

import com.smartcampus.common.model.entity.monitor.AlertRule;

import java.util.List;

/**
 * 告警规则服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface AlertRuleService {

    /**
     * 保存告警规则
     *
     * @param rule 告警规则
     */
    void save(AlertRule rule);

    /**
     * 根据ID获取告警规则
     *
     * @param id 规则ID
     * @return 告警规则
     */
    AlertRule getById(Long id);

    /**
     * 根据类型查询告警规则
     *
     * @param ruleType 规则类型
     * @return 告警规则列表
     */
    List<AlertRule> findByType(String ruleType);

    /**
     * 查询所有启用的告警规则
     *
     * @return 启用的告警规则列表
     */
    List<AlertRule> findEnabledRules();

    /**
     * 更新告警规则
     *
     * @param rule 告警规则
     */
    void update(AlertRule rule);

    /**
     * 删除告警规则
     *
     * @param id 规则ID
     */
    void delete(Long id);
}
