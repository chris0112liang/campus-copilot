package com.smartcampus.monitoring.alert;

import com.smartcampus.monitoring.config.MonitoringTestConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 钉钉告警发送器测试
 * 
 * TDD测试先行：验证钉钉告警功能
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@SpringBootTest
@Import(MonitoringTestConfig.class)
@TestPropertySource(properties = {
    "dingtalk.webhook=https://oapi.dingtalk.com/robot/send?access_token=test",
    "dingtalk.enabled=false"
})
@DisplayName("钉钉告警发送器测试（TDD）")
class DingTalkAlertSenderTest {

    @Autowired(required = false)
    private DingTalkAlertSender dingTalkAlertSender;

    @Test
    @DisplayName("测试1: 验证钉钉告警配置Bean创建")
    void testDingTalkAlertSenderBeanCreated() {
        // Given: 配置了钉钉Webhook
        // When: Spring容器启动
        // Then: DingTalkAlertSender Bean应该被创建
        assertNotNull(dingTalkAlertSender, "DingTalkAlertSender Bean应该被创建");
    }

    @Test
    @DisplayName("测试2: 验证告警消息格式化")
    void testAlertMessageFormatting() {
        // Given: 告警信息
        String title = "CPU使用率过高";
        String content = "当前CPU使用率85%，超过阈值80%";
        
        // When: 格式化消息
        String formatted = dingTalkAlertSender.formatMessage(title, content);
        
        // Then: 消息应该被正确格式化
        assertNotNull(formatted, "格式化后的消息不应为空");
        assertTrue(formatted.contains(title), "消息应该包含标题");
        assertTrue(formatted.contains(content), "消息应该包含内容");
    }

    @Test
    @DisplayName("测试3: 验证告警发送（测试模式不实际发送）")
    void testAlertSendingInTestMode() {
        // Given: 测试模式（dingtalk.enabled=false）
        String title = "测试告警";
        String content = "这是一条测试告警消息";
        
        // When: 发送告警
        boolean sent = dingTalkAlertSender.sendAlert(title, content);
        
        // Then: 测试模式应该返回true（模拟发送成功）
        assertTrue(sent, "测试模式应该返回true");
    }

    @Test
    @DisplayName("测试4: 验证Webhook配置")
    void testWebhookConfiguration() {
        // Given: 配置了Webhook地址
        // When: 获取Webhook地址
        String webhook = dingTalkAlertSender.getWebhook();
        
        // Then: Webhook应该被正确配置
        assertNotNull(webhook, "Webhook地址不应为空");
        assertTrue(webhook.startsWith("https://oapi.dingtalk.com"), 
            "Webhook应该是钉钉官方地址");
    }
}
