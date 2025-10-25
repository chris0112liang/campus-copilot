package com.smartcampus.notice.engine;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.smartcampus.notice.entity.PushRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 推送规则评估引擎
 *
 * <p>负责评估推送规则的条件是否匹配，并返回符合条件的规则列表。
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Component
public class RuleEngine {

    /**
     * 评估单个规则是否匹配
     *
     * @param rule 推送规则
     * @param context 上下文数据（包含用户信息、通知信息等）
     * @return true-匹配，false-不匹配
     */
    public boolean evaluateRule(PushRule rule, Map<String, Object> context) {
        // 规则未启用，不匹配
        if (rule.getStatus() != 1) {
            return false;
        }

        // 解析规则条件
        JSONObject conditions;
        try {
            conditions = JSONUtil.parseObj(rule.getConditions());
        } catch (Exception e) {
            log.error("解析规则条件失败，规则ID: {}, 条件: {}", rule.getId(), rule.getConditions(), e);
            return false;
        }

        // 遍历规则条件，检查是否全部匹配
        for (String key : conditions.keySet()) {
            Object ruleValue = conditions.get(key);
            Object contextValue = context.get(key);

            // 如果上下文中没有该字段，不匹配
            if (contextValue == null) {
                log.debug("规则ID: {} 不匹配，缺少字段: {}", rule.getId(), key);
                return false;
            }

            // 比较值是否相等（支持字符串、数字、布尔值）
            if (!matchValue(ruleValue, contextValue)) {
                log.debug("规则ID: {} 不匹配，字段: {}, 规则值: {}, 上下文值: {}",
                        rule.getId(), key, ruleValue, contextValue);
                return false;
            }
        }

        log.debug("规则ID: {} 匹配成功", rule.getId());
        return true;
    }

    /**
     * 查找所有匹配的规则
     *
     * @param rules 规则列表
     * @param context 上下文数据
     * @return 匹配的规则列表（按优先级和执行顺序排序）
     */
    public List<PushRule> findMatchingRules(List<PushRule> rules, Map<String, Object> context) {
        return rules.stream()
                .filter(rule -> evaluateRule(rule, context))
                .sorted(Comparator.comparing(PushRule::getPriority, Comparator.reverseOrder())
                        .thenComparing(PushRule::getExecuteOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    /**
     * 获取最高优先级的匹配规则
     *
     * @param rules 规则列表
     * @param context 上下文数据
     * @return 最高优先级的规则，如果没有匹配的规则返回null
     */
    public PushRule findTopPriorityRule(List<PushRule> rules, Map<String, Object> context) {
        List<PushRule> matchingRules = findMatchingRules(rules, context);
        return matchingRules.isEmpty() ? null : matchingRules.get(0);
    }

    /**
     * 比较规则值和上下文值是否匹配
     *
     * @param ruleValue 规则中的值
     * @param contextValue 上下文中的值
     * @return true-匹配，false-不匹配
     */
    private boolean matchValue(Object ruleValue, Object contextValue) {
        // 类型转换后比较
        String ruleStr = String.valueOf(ruleValue);
        String contextStr = String.valueOf(contextValue);

        // 忽略大小写比较
        return ruleStr.equalsIgnoreCase(contextStr);
    }
}
