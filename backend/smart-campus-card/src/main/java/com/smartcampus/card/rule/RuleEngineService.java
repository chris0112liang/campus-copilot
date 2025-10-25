package com.smartcampus.card.rule;

import lombok.extern.slf4j.Slf4j;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.RulesEngine;
import org.jeasy.rules.core.DefaultRulesEngine;
import org.springframework.stereotype.Service;

import com.smartcampus.card.entity.CardTransaction;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * 规则引擎服务 - B2任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 管理和执行异常检测规则，支持热更新、优先级、性能优化
 */
@Slf4j
@Service
public class RuleEngineService {

    /**
     * 规则存储（使用ConcurrentHashMap支持并发访问）
     */
    private final Map<String, AnomalyRule> ruleRegistry = new ConcurrentHashMap<>();

    /**
     * 规则引擎实例
     */
    private final RulesEngine rulesEngine;

    /**
     * 规则执行统计
     */
    private final Map<String, Long> ruleStatistics = new ConcurrentHashMap<>();
    private static final Pattern SIMPLE_DSL_PATTERN = Pattern.compile(
            "WHEN\\s+(\\w+)\\s*(>=|<=|>|<|==)\\s*(\\d+(?:\\.\\d+)?)\\s+THEN\\s+alert\\(['\"](.+?)['\"]\\)",
            Pattern.CASE_INSENSITIVE);
    private static final AtomicInteger DSL_RULE_SEQ = new AtomicInteger(1);

    public RuleEngineService() {
        // 初始化规则引擎（跳过失败规则，继续执行其他规则）
        this.rulesEngine = new DefaultRulesEngine();
    }

    /**
     * 注册规则（支持热更新）
     *
     * @param rule 规则对象
     */
    public void registerRule(AnomalyRule rule) {
        if (rule == null || rule.getRuleId() == null) {
            throw new IllegalArgumentException("规则不能为空");
        }

        ruleRegistry.put(rule.getRuleId(), rule);
        log.info("注册规则成功：{} (优先级: {})", rule.getRuleName(), rule.getPriority());
    }

    /**
     * 更新规则（热更新）
     *
     * @param rule 新规则对象
     */
    public void updateRule(AnomalyRule rule) {
        if (rule == null || rule.getRuleId() == null) {
            throw new IllegalArgumentException("规则不能为空");
        }

        if (!ruleRegistry.containsKey(rule.getRuleId())) {
            throw new IllegalArgumentException("规则不存在: " + rule.getRuleId());
        }

        ruleRegistry.put(rule.getRuleId(), rule);
        log.info("更新规则成功：{}", rule.getRuleName());
    }

    /**
     * 删除规则
     *
     * @param ruleId 规则ID
     */
    public void removeRule(String ruleId) {
        AnomalyRule removed = ruleRegistry.remove(ruleId);
        if (removed != null) {
            log.info("删除规则成功：{}", removed.getRuleName());
        }
    }

    /**
     * 执行所有匹配的规则
     *
     * @param transaction 交易对象
     * @return 执行结果列表
     */
    public List<String> executeRules(Object transaction) {
        if (transaction == null) {
            return Collections.emptyList();
        }

        Facts facts = new Facts();
        facts.put("transaction", transaction);

        List<AnomalyRule> activeRules = ruleRegistry.values().stream()
                .filter(AnomalyRule::isEnabled)
                .sorted()
                .toList();

        if (activeRules.isEmpty()) {
            return Collections.emptyList();
        }

        Rules rules = new Rules();
        activeRules.forEach(rules::register);
        rulesEngine.fire(rules, facts);

        List<String> results = new ArrayList<>();
        for (AnomalyRule rule : activeRules) {
            String resultKey = "result_" + rule.getRuleId();
            if (facts.asMap().containsKey(resultKey)) {
                Object value = facts.get(resultKey);
                if (value instanceof String resultText && !resultText.isEmpty()) {
                    results.add(resultText);
                }
                ruleStatistics.merge(rule.getRuleId(), 1L, Long::sum);
            }
        }

        return results;
    }

    /**
     * 从DSL注册规则（简化实现）
     *
     * @param dsl 规则DSL字符串
     */
    public void registerRuleFromDSL(String dsl) {
        if (dsl == null || dsl.trim().isEmpty()) {
            throw new IllegalArgumentException("无效的规则语法");
        }

        // 简化的DSL解析（实际应该有完整的语法解析器）
        // 格式示例: "WHEN amount > 500 THEN alert('Large amount')"
        Matcher matcher = SIMPLE_DSL_PATTERN.matcher(dsl.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("无效的规则语法");
        }

        String field = matcher.group(1).toLowerCase(Locale.ROOT);
        String operator = matcher.group(2);
        BigDecimal threshold = new BigDecimal(matcher.group(3));
        String message = matcher.group(4);

        if (!"amount".equals(field)) {
            throw new IllegalArgumentException("仅支持对amount字段的DSL解析");
        }

        AnomalyRule rule = AnomalyRule.builder()
                .ruleId("DSL_RULE_" + DSL_RULE_SEQ.getAndIncrement())
                .ruleName("DSL自动生成规则")
                .priority(5)
                .condition(tx -> {
                    if (!(tx instanceof CardTransaction cardTx) || cardTx.getAmount() == null) {
                        return false;
                    }
                    int compare = cardTx.getAmount().compareTo(threshold);
                    return switch (operator) {
                        case ">" -> compare > 0;
                        case ">=" -> compare >= 0;
                        case "<" -> compare < 0;
                        case "<=" -> compare <= 0;
                        case "==" -> compare == 0;
                        default -> false;
                    };
                })
                .action(tx -> message)
                .build();

        registerRule(rule);
    }

    /**
     * 获取规则统计信息
     *
     * @return 规则ID -> 执行次数映射
     */
    public Map<String, Long> getRuleStatistics() {
        return new HashMap<>(ruleStatistics);
    }

    /**
     * 获取所有已注册规则
     *
     * @return 规则列表
     */
    public List<AnomalyRule> getAllRules() {
        return new ArrayList<>(ruleRegistry.values());
    }

    /**
     * 根据ID获取规则
     *
     * @param ruleId 规则ID
     * @return 规则对象
     */
    public AnomalyRule getRule(String ruleId) {
        return ruleRegistry.get(ruleId);
    }

    /**
     * 启用规则
     *
     * @param ruleId 规则ID
     */
    public void enableRule(String ruleId) {
        AnomalyRule rule = ruleRegistry.get(ruleId);
        if (rule != null) {
            rule.setEnabled(true);
            log.info("启用规则：{}", rule.getRuleName());
        }
    }

    /**
     * 禁用规则
     *
     * @param ruleId 规则ID
     */
    public void disableRule(String ruleId) {
        AnomalyRule rule = ruleRegistry.get(ruleId);
        if (rule != null) {
            rule.setEnabled(false);
            log.info("禁用规则：{}", rule.getRuleName());
        }
    }

    /**
     * 清空所有规则
     */
    public void clearRules() {
        ruleRegistry.clear();
        ruleStatistics.clear();
        log.info("已清空所有规则");
    }

    /**
     * 获取规则数量
     *
     * @return 规则总数
     */
    public int getRuleCount() {
        return ruleRegistry.size();
    }

    /**
     * 获取启用的规则数量
     *
     * @return 启用规则数
     */
    public long getEnabledRuleCount() {
        return ruleRegistry.values().stream()
                .filter(AnomalyRule::isEnabled)
                .count();
    }
}
