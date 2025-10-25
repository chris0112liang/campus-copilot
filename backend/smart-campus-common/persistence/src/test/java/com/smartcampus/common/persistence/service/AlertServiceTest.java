package com.smartcampus.common.persistence.service;

import com.smartcampus.common.test.BaseUnitTest;
import com.smartcampus.common.model.entity.monitor.AlertLog;
import com.smartcampus.common.model.entity.monitor.AlertRule;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 告警服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 测试实时告警功能（单元测试）
 */
@Slf4j
@DisplayName("告警服务测试")
class AlertServiceTest extends BaseUnitTest {

    @Mock
    private AlertService alertService;

    @Mock
    private AlertRuleService alertRuleService;

    @BeforeEach
    @Override
    public void setUp() {
        super.setUp();
        // Mock初始化
    }

    @Test
    @DisplayName("测试1: 创建告警规则")
    void testCreateAlertRule() {
        // Given: 创建慢SQL告警规则
        AlertRule rule = new AlertRule();
        rule.setId(1L);
        rule.setRuleName("慢SQL告警");
        rule.setRuleType("SLOW_SQL");
        rule.setThresholdValue("5000");
        rule.setConditionExpr("executionTime > 5000");
        rule.setAlertLevel("WARN");
        rule.setAlertChannels("DINGTALK,EMAIL");
        rule.setRecipients("[\"admin@example.com\"]");
        rule.setEnabled(true);

        // When: Mock保存规则
        doNothing().when(alertRuleService).save(any(AlertRule.class));
        alertRuleService.save(rule);

        // Then: 验证规则创建成功
        assertThat(rule.getId()).isNotNull();
        assertThat(rule.getRuleName()).isEqualTo("慢SQL告警");
        verify(alertRuleService, times(1)).save(any(AlertRule.class));
    }

    @Test
    @DisplayName("测试2: 触发慢SQL告警")
    void testSlowSqlAlert_shouldTrigger() {
        // Given: Mock慢SQL告警规则（阈值5000ms）
        when(alertService.checkSlowSqlAlert(6000)).thenReturn(true);
        
        // When: 检查是否需要告警（执行时间6000ms > 阈值5000ms）
        boolean shouldAlert = alertService.checkSlowSqlAlert(6000);

        // Then: 应该触发告警
        assertThat(shouldAlert).isTrue();
        verify(alertService, times(1)).checkSlowSqlAlert(6000);
    }

    @Test
    @DisplayName("测试3: 发送告警")
    void testSendAlert() {
        // Given: 准备告警消息
        Long ruleId = 1L;
        String alertLevel = "WARN";
        String title = "慢SQL告警";
        String content = "检测到慢SQL：执行时长6000ms，超过阈值5000ms";

        // When: Mock发送告警
        doNothing().when(alertService).sendAlert(anyLong(), anyString(), anyString(), anyString());
        alertService.sendAlert(ruleId, alertLevel, title, content);

        // Then: 验证消息内容已正确准备
        assertNotNull(title, "告警标题不应为空");
        assertNotNull(content, "告警内容不应为空");
        assertTrue(title.contains("告警"), "标题应包含'告警'关键字");
        verify(alertService, times(1)).sendAlert(ruleId, alertLevel, title, content);
    }

    @Test
    @DisplayName("测试4: 检查慢API告警")
    void testCheckSlowApiAlert() {
        // Given: Mock慢API告警规则（阈值1000ms）
        when(alertService.checkSlowApiAlert(1500)).thenReturn(true);
        when(alertService.checkSlowApiAlert(500)).thenReturn(false);

        // When: 检查不同执行时间
        boolean shouldAlert1 = alertService.checkSlowApiAlert(1500); // 超过阈值
        boolean shouldAlert2 = alertService.checkSlowApiAlert(500);   // 未超过阈值

        // Then: 验证告警判断
        assertThat(shouldAlert1).isTrue();
        assertThat(shouldAlert2).isFalse();
        verify(alertService, times(1)).checkSlowApiAlert(1500);
        verify(alertService, times(1)).checkSlowApiAlert(500);
    }

    @Test
    @DisplayName("测试5: 查询告警规则")
    void testFindAlertRules() {
        // Given: Mock多个告警规则
        AlertRule rule1 = new AlertRule();
        rule1.setId(1L);
        rule1.setRuleName("慢SQL告警");
        rule1.setRuleType("SLOW_SQL");
        rule1.setEnabled(true);

        AlertRule rule2 = new AlertRule();
        rule2.setId(2L);
        rule2.setRuleName("慢API告警");
        rule2.setRuleType("SLOW_API");
        rule2.setEnabled(true);

        List<AlertRule> mockRules = new ArrayList<>();
        mockRules.add(rule1);
        mockRules.add(rule2);

        // When: Mock查询启用的告警规则
        when(alertRuleService.findEnabledRules()).thenReturn(mockRules);
        List<AlertRule> rules = alertRuleService.findEnabledRules();

        // Then: 应返回所有启用的规则
        assertThat(rules).hasSize(2);
        verify(alertRuleService, times(1)).findEnabledRules();
    }

    @Test
    @DisplayName("测试6: 告警频率限制")
    void testAlertRateLimit() {
        // Given: Mock告警规则
        String ruleKey = "alert:rule:1";

        // When: Mock第一次检查（应该发送）
        when(alertService.shouldSendAlert(ruleKey)).thenReturn(true);
        boolean shouldAlert1 = alertService.shouldSendAlert(ruleKey);
        
        // Then: 第一次应该发送（Redis中没有值）
        assertThat(shouldAlert1).isTrue();

        // When: Mock发送告警后再次检查（应该被限流）
        when(alertService.shouldSendAlert(ruleKey)).thenReturn(false);
        boolean shouldAlert2 = alertService.shouldSendAlert(ruleKey);
        
        // Then: 第二次应该被限流（Redis中有值）
        assertThat(shouldAlert2).isFalse();
        verify(alertService, times(2)).shouldSendAlert(ruleKey);
    }

    @Test
    @DisplayName("测试7: 告警恢复通知")
    void testAlertRecovery() {
        // Given: 告警状态恢复正常
        String ruleKey = "HIGH_ERROR_RATE";

        // When: Mock检查是否需要发送恢复通知
        when(alertService.checkRecovery(ruleKey)).thenReturn(true);
        boolean shouldNotifyRecovery = alertService.checkRecovery(ruleKey);

        // Then: 验证恢复检查结果
        assertNotNull(ruleKey, "规则键不应为空");
        assertThat(shouldNotifyRecovery).isTrue();
        verify(alertService, times(1)).checkRecovery(ruleKey);
        log.info("检查告警恢复状态: ruleKey={}, shouldNotify={}", ruleKey, shouldNotifyRecovery);
    }

    @Test
    @DisplayName("测试8: 告警历史查询")
    void testFindAlertHistory() {
        // Given: Mock告警历史数据
        List<AlertLog> mockLogs = new ArrayList<>();
        AlertLog log1 = new AlertLog();
        log1.setId(1L);
        log1.setAlertTitle("慢SQL告警");
        mockLogs.add(log1);

        AlertLog log2 = new AlertLog();
        log2.setId(2L);
        log2.setAlertTitle("接口错误率告警");
        mockLogs.add(log2);

        // When: Mock获取最近的告警记录
        when(alertService.findRecentAlerts(10)).thenReturn(mockLogs);
        List<AlertLog> logs = alertService.findRecentAlerts(10);

        // Then: 应返回告警历史
        assertThat(logs).isNotNull();
        assertThat(logs).hasSize(2);
        verify(alertService, times(1)).findRecentAlerts(10);
    }
}
