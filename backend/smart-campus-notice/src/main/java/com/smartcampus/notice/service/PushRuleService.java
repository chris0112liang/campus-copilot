package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.notice.entity.PushRule;

import java.util.List;
import java.util.Map;

/**
 * 推送规则服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface PushRuleService {

    /**
     * 分页查询推送规则
     *
     * @param page 分页参数
     * @param ruleCode 规则编码（可选）
     * @param ruleName 规则名称（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    Page<PushRule> pageRules(Page<PushRule> page, String ruleCode, String ruleName, Integer status);

    /**
     * 根据ID查询规则详情
     *
     * @param id 规则ID
     * @return 规则详情
     */
    PushRule getRuleById(Long id);

    /**
     * 根据规则编码查询规则
     *
     * @param ruleCode 规则编码
     * @return 规则详情
     */
    PushRule getRuleByCode(String ruleCode);

    /**
     * 创建推送规则
     *
     * @param rule 规则信息
     * @return 创建后的规则
     */
    PushRule createRule(PushRule rule);

    /**
     * 更新推送规则
     *
     * @param id 规则ID
     * @param rule 规则信息
     * @return 更新后的规则
     */
    PushRule updateRule(Long id, PushRule rule);

    /**
     * 删除推送规则
     *
     * @param id 规则ID
     */
    void deleteRule(Long id);

    /**
     * 启用/禁用规则
     *
     * @param id 规则ID
     * @param status 状态（0禁用 1启用）
     */
    void updateRuleStatus(Long id, Integer status);

    /**
     * 获取所有启用的规则（按优先级排序）
     *
     * @return 规则列表
     */
    List<PushRule> getEnabledRules();

    /**
     * 评估规则（测试规则条件）
     *
     * @param ruleCode 规则编码
     * @param context 测试上下文数据
     * @return 是否匹配
     */
    boolean evaluateRule(String ruleCode, Map<String, Object> context);

    /**
     * 查找匹配的规则
     *
     * @param context 上下文数据
     * @return 匹配的规则列表（按优先级排序）
     */
    List<PushRule> findMatchingRules(Map<String, Object> context);
}
