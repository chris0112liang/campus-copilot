package com.smartcampus.card.rule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.api.Rule;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 异常检测规则实体 - B2任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 封装异常检测规则，支持动态条件和动作
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class AnomalyRule implements Rule {

    /**
     * 规则ID（唯一标识）
     */
    private String ruleId;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则描述
     */
    private String description;

    /**
     * 优先级（数字越小优先级越高）
     */
    @Builder.Default
    private int priority = 100;

    /**
     * 是否启用
     */
    @Builder.Default
    private boolean enabled = true;

    /**
     * 条件判断函数
     */
    private Predicate<Object> condition;

    /**
     * 执行动作函数
     */
    private Function<Object, String> action;

    /**
     * 执行次数统计
     */
    @Builder.Default
    private long executionCount = 0;

    @Override
    public String getName() {
        return ruleId;
    }

    @Override
    public String getDescription() {
        return description != null ? description : ruleName;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public boolean evaluate(Facts facts) {
        if (!enabled) {
            return false;
        }
        
        Object transaction = facts.get("transaction");
        if (transaction == null || condition == null) {
            return false;
        }
        
        try {
            return condition.test(transaction);
        } catch (Exception e) {
            // 规则执行异常，返回false
            return false;
        }
    }

    @Override
    public void execute(Facts facts) throws Exception {
        Object transaction = facts.get("transaction");
        if (transaction != null && action != null) {
            String result = action.apply(transaction);
            facts.put("result_" + ruleId, result);
            executionCount++;
        }
    }

    /**
     * 比较规则（按优先级）
     */
    @Override
    public int compareTo(Rule other) {
        return Integer.compare(this.getPriority(), other.getPriority());
    }
}
