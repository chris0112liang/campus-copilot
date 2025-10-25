package com.smartcampus.card.rule;
import com.smartcampus.card.BaseTest;

import com.smartcampus.card.entity.CardTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * 规则引擎服务测试类 - B2任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 测试规则引擎框架：规则热更新、优先级、冲突解决、性能（1000条规则≤50ms）
 */
@DisplayName("B2: 规则引擎框架测试")
class RuleEngineServiceTest extends BaseTest {

    private RuleEngineService ruleEngineService;
    private CardTransaction transaction;

    @BeforeEach
    public void setUp() {
        super.setUp();
        ruleEngineService = new RuleEngineService();

        // 创建测试交易
        transaction = new CardTransaction();
        transaction.setId(1L);
        transaction.setTransactionNo("TXN0000000001");
        transaction.setCardId(1L);
        transaction.setAmount(new BigDecimal("600.00"));
        transaction.setTransactionTime(LocalDateTime.now().withHour(2)); // 凌晨2点
        transaction.setStatus("SUCCESS");
    }

    @Test
    @DisplayName("测试1: 规则热更新（无需重启）")
    void should_HotReloadRules_When_RulesUpdated() {
        // Given - 初始规则
        AnomalyRule initialRule = AnomalyRule.builder()
                .ruleId("RULE_001")
                .ruleName("大额交易检测")
                .priority(1)
                .condition(tx -> ((CardTransaction) tx).getAmount().compareTo(new BigDecimal("500")) > 0)
                .action(tx -> "检测到大额交易")
                .build();

        ruleEngineService.registerRule(initialRule);

        // When - 执行规则
        List<String> results1 = ruleEngineService.executeRules(transaction);
        assertThat(results1).hasSize(1);
        assertThat(results1.get(0)).contains("大额交易");

        // When - 热更新规则（修改阈值）
        AnomalyRule updatedRule = AnomalyRule.builder()
                .ruleId("RULE_001")
                .ruleName("大额交易检测（已更新）")
                .priority(1)
                .condition(tx -> ((CardTransaction) tx).getAmount().compareTo(new BigDecimal("1000")) > 0)
                .action(tx -> "检测到超大额交易")
                .build();

        ruleEngineService.updateRule(updatedRule);

        // Then - 新规则立即生效（600元不再触发）
        List<String> results2 = ruleEngineService.executeRules(transaction);
        assertThat(results2).isEmpty(); // 600 < 1000，不触发
    }

    @Test
    @DisplayName("测试2: 规则优先级和执行顺序")
    void should_ExecuteByPriority_When_MultipleRules() {
        // Given - 注册多个规则（不同优先级）
        AnomalyRule highPriorityRule = AnomalyRule.builder()
                .ruleId("RULE_HIGH")
                .ruleName("高优先级规则")
                .priority(1) // 最高优先级
                .condition(tx -> true)
                .action(tx -> "HIGH")
                .build();

        AnomalyRule mediumPriorityRule = AnomalyRule.builder()
                .ruleId("RULE_MEDIUM")
                .ruleName("中优先级规则")
                .priority(5)
                .condition(tx -> true)
                .action(tx -> "MEDIUM")
                .build();

        AnomalyRule lowPriorityRule = AnomalyRule.builder()
                .ruleId("RULE_LOW")
                .ruleName("低优先级规则")
                .priority(10)
                .condition(tx -> true)
                .action(tx -> "LOW")
                .build();

        ruleEngineService.registerRule(mediumPriorityRule);
        ruleEngineService.registerRule(lowPriorityRule);
        ruleEngineService.registerRule(highPriorityRule);

        // When - 执行规则
        List<String> results = ruleEngineService.executeRules(transaction);

        // Then - 验证按优先级顺序执行
        assertThat(results).hasSize(3);
        assertThat(results.get(0)).isEqualTo("HIGH");
        assertThat(results.get(1)).isEqualTo("MEDIUM");
        assertThat(results.get(2)).isEqualTo("LOW");
    }

    @Test
    @DisplayName("测试3: 规则冲突解决")
    void should_ResolveConflict_When_MultipleRulesMatch() {
        // Given - 两个冲突的规则（同一类型，不同结论）
        AnomalyRule rule1 = AnomalyRule.builder()
                .ruleId("RULE_A")
                .ruleName("规则A：认为是正常交易")
                .priority(5)
                .condition(tx -> ((CardTransaction) tx).getAmount().compareTo(new BigDecimal("500")) > 0)
                .action(tx -> "NORMAL")
                .build();

        AnomalyRule rule2 = AnomalyRule.builder()
                .ruleId("RULE_B")
                .ruleName("规则B：认为是异常交易")
                .priority(3) // 更高优先级
                .condition(tx -> ((CardTransaction) tx).getAmount().compareTo(new BigDecimal("500")) > 0)
                .action(tx -> "ANOMALY")
                .build();

        ruleEngineService.registerRule(rule1);
        ruleEngineService.registerRule(rule2);

        // When - 执行规则
        List<String> results = ruleEngineService.executeRules(transaction);

        // Then - 高优先级规则的结论应该被采纳
        assertThat(results.get(0)).isEqualTo("ANOMALY"); // rule2优先级更高
    }

    @Test
    @DisplayName("测试4: 规则性能（1000条规则≤50ms）")
    void should_ExecuteFast_When_1000Rules() {
        // Given - 注册1000条规则
        for (int i = 0; i < 1000; i++) {
            final int index = i;
            AnomalyRule rule = AnomalyRule.builder()
                    .ruleId("RULE_" + i)
                    .ruleName("规则" + i)
                    .priority(i)
                    .condition(tx -> index % 100 == 0) // 每100条规则有1条会匹配
                    .action(tx -> "Result_" + index)
                    .build();
            ruleEngineService.registerRule(rule);
        }

        // When - 测量执行时间
        long startTime = System.currentTimeMillis();
        List<String> results = ruleEngineService.executeRules(transaction);
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        // Then - 验证性能
        assertThat(executionTime).isLessThan(50); // 小于50ms
        assertThat(results).hasSizeGreaterThan(0); // 至少有部分规则匹配
        System.out.println("执行1000条规则耗时: " + executionTime + "ms, 匹配规则数: " + results.size());
    }

    @Test
    @DisplayName("测试5: 规则DSL语法验证")
    void should_ValidateRuleDSL_When_InvalidSyntax() {
        // Given - 错误的规则定义
        String invalidRuleDSL = "WHEN amount > 500 THEN INVALID_ACTION";

        // When & Then - 应该抛出验证异常
        assertThatThrownBy(() -> ruleEngineService.registerRuleFromDSL(invalidRuleDSL))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("无效的规则语法");
    }

    @Test
    @DisplayName("测试6: 规则启用/禁用")
    void should_SkipDisabledRules_When_ExecutingRules() {
        // Given - 注册规则并禁用
        AnomalyRule rule = AnomalyRule.builder()
                .ruleId("RULE_DISABLED")
                .ruleName("已禁用规则")
                .priority(1)
                .enabled(false) // 禁用
                .condition(tx -> true)
                .action(tx -> "SHOULD_NOT_EXECUTE")
                .build();

        ruleEngineService.registerRule(rule);

        // When - 执行规则
        List<String> results = ruleEngineService.executeRules(transaction);

        // Then - 禁用的规则不应执行
        assertThat(results).isEmpty();
    }

    @Test
    @DisplayName("测试7: 规则链式执行")
    void should_ExecuteRuleChain_When_RulesDependent() {
        // Given - 规则A的结果影响规则B
        ruleEngineService.registerRule(AnomalyRule.builder()
                .ruleId("RULE_STEP1")
                .ruleName("步骤1：检查金额")
                .priority(1)
                .condition(tx -> ((CardTransaction) tx).getAmount().compareTo(new BigDecimal("500")) > 0)
                .action(tx -> {
                    ((CardTransaction) tx).setRemark("LARGE_AMOUNT"); // 设置标记
                    return "Step1: Large amount detected";
                })
                .build());

        ruleEngineService.registerRule(AnomalyRule.builder()
                .ruleId("RULE_STEP2")
                .ruleName("步骤2：检查时间")
                .priority(2)
                .condition(tx -> "LARGE_AMOUNT".equals(((CardTransaction) tx).getRemark()) // 依赖步骤1
                        && ((CardTransaction) tx).getTransactionTime().getHour() < 6)
                .action(tx -> "Step2: Large amount at midnight - HIGH RISK")
                .build());

        // When
        List<String> results = ruleEngineService.executeRules(transaction);

        // Then - 两个规则都应执行
        assertThat(results).hasSize(2);
        assertThat(results.get(1)).contains("HIGH RISK");
    }

    @Test
    @DisplayName("测试8: 规则统计信息")
    void should_CollectStatistics_When_RulesExecuted() {
        // Given - 注册规则
        AnomalyRule rule = AnomalyRule.builder()
                .ruleId("RULE_STATS")
                .ruleName("统计测试规则")
                .priority(1)
                .condition(tx -> true)
                .action(tx -> "Executed")
                .build();

        ruleEngineService.registerRule(rule);

        // When - 执行多次
        for (int i = 0; i < 10; i++) {
            ruleEngineService.executeRules(transaction);
        }

        // Then - 获取统计信息
        Map<String, Long> statistics = ruleEngineService.getRuleStatistics();
        assertThat(statistics.get("RULE_STATS")).isEqualTo(10L); // 执行了10次
    }

    @Test
    @DisplayName("测试9: 规则删除")
    void should_RemoveRule_When_NoLongerNeeded() {
        // Given
        AnomalyRule rule = AnomalyRule.builder()
                .ruleId("RULE_TO_DELETE")
                .ruleName("待删除规则")
                .priority(1)
                .condition(tx -> true)
                .action(tx -> "Result")
                .build();

        ruleEngineService.registerRule(rule);
        assertThat(ruleEngineService.executeRules(transaction)).hasSize(1);

        // When - 删除规则
        ruleEngineService.removeRule("RULE_TO_DELETE");

        // Then - 规则不再执行
        assertThat(ruleEngineService.executeRules(transaction)).isEmpty();
    }

    @Test
    @DisplayName("测试10: 复杂规则组合（AND/OR逻辑）")
    void should_SupportComplexLogic_When_CombiningConditions() {
        // Given - 复杂条件：(金额>500 AND 时间<6) OR 卡片被冻结
        AnomalyRule complexRule = AnomalyRule.builder()
                .ruleId("RULE_COMPLEX")
                .ruleName("复杂组合规则")
                .priority(1)
                .condition(tx -> {
                    CardTransaction t = (CardTransaction) tx;
                    boolean largeAmountAtNight = t.getAmount().compareTo(new BigDecimal("500")) > 0
                            && t.getTransactionTime().getHour() < 6;
                    boolean cardFrozen = "FROZEN".equals(t.getStatus());
                    return largeAmountAtNight || cardFrozen;
                })
                .action(tx -> "COMPLEX_CONDITION_MET")
                .build();

        ruleEngineService.registerRule(complexRule);

        // When
        List<String> results = ruleEngineService.executeRules(transaction);

        // Then - 满足条件（大额且深夜）
        assertThat(results).hasSize(1);
        assertThat(results.get(0)).isEqualTo("COMPLEX_CONDITION_MET");
    }
}
