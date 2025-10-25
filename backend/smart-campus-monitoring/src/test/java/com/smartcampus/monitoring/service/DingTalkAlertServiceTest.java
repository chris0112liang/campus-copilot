package com.smartcampus.monitoring.service;

import com.smartcampus.monitoring.dto.AlertMessage;
import com.smartcampus.monitoring.enums.AlertLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 钉钉告警服务测试类
 * TDD Phase 3: 先写测试，验证钉钉告警功能
 *
 * @author BaSui
 * @date 2025-10-18
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("钉钉告警服务测试")
class DingTalkAlertServiceTest  {

    @Mock
    private RestTemplate restTemplate;

    private DingTalkAlertService dingTalkAlertService;

    private static final String TEST_WEBHOOK = "https://oapi.dingtalk.com/robot/send?access_token=test_token";

    @BeforeEach
    public void setUp() {
        dingTalkAlertService = new DingTalkAlertService(restTemplate, TEST_WEBHOOK, true);
    }

    @Test
    @DisplayName("测试发送文本告警消息")
    void testSendTextAlert() {
        // Given
        AlertMessage alert = AlertMessage.builder()
                .title("CPU使用率告警")
                .content("CPU使用率达到90%，请及时处理")
                .level(AlertLevel.WARNING)
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

        // When
        boolean result = dingTalkAlertService.sendAlert(alert);

        // Then
        assertThat(result).isTrue();
        verify(restTemplate, times(1)).postForObject(anyString(), any(), any());
    }

    @Test
    @DisplayName("测试发送Markdown格式告警")
    void testSendMarkdownAlert() {
        // Given
        AlertMessage alert = AlertMessage.builder()
                .title("慢SQL告警")
                .content("### 慢SQL检测\n\n执行时间: 5000ms\n\nSQL: SELECT * FROM users")
                .level(AlertLevel.ERROR)
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

        // When
        boolean result = dingTalkAlertService.sendMarkdownAlert(alert);

        // Then
        assertThat(result).isTrue();
        verify(restTemplate, times(1)).postForObject(anyString(), any(), any());
    }

    @Test
    @DisplayName("测试告警失败场景")
    void testSendAlertFailure() {
        // Given
        AlertMessage alert = AlertMessage.builder()
                .title("测试告警")
                .content("测试内容")
                .level(AlertLevel.INFO)
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenThrow(new RuntimeException("网络错误"));

        // When
        boolean result = dingTalkAlertService.sendAlert(alert);

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("测试Webhook为空时抛出异常")
    void testEmptyWebhookThrowsException() {
        assertThatThrownBy(() -> new DingTalkAlertService(restTemplate, null, true))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Webhook URL不能为空");
    }

    @Test
    @DisplayName("测试告警禁用时不发送消息")
    void testAlertDisabled() {
        // Given
        DingTalkAlertService disabledService = new DingTalkAlertService(restTemplate, TEST_WEBHOOK, false);
        AlertMessage alert = AlertMessage.builder()
                .title("测试")
                .content("测试")
                .level(AlertLevel.INFO)
                .build();

        // When
        boolean result = disabledService.sendAlert(alert);

        // Then
        assertThat(result).isFalse();
        verify(restTemplate, never()).postForObject(anyString(), any(), any());
    }

    @Test
    @DisplayName("测试@所有人功能")
    void testAtAllFeature() {
        // Given
        AlertMessage alert = AlertMessage.builder()
                .title("严重告警")
                .content("系统崩溃")
                .level(AlertLevel.CRITICAL)
                .atAll(true)
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

        // When
        boolean result = dingTalkAlertService.sendAlert(alert);

        // Then
        assertThat(result).isTrue();
        verify(restTemplate, times(1)).postForObject(anyString(), any(), any());
    }

    @Test
    @DisplayName("测试@指定用户功能")
    void testAtMobileFeature() {
        // Given
        AlertMessage alert = AlertMessage.builder()
                .title("重要告警")
                .content("数据库连接失败")
                .level(AlertLevel.ERROR)
                .atMobiles(new String[]{"13800138000", "13900139000"})
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

        // When
        boolean result = dingTalkAlertService.sendAlert(alert);

        // Then
        assertThat(result).isTrue();
        verify(restTemplate, times(1)).postForObject(anyString(), any(), any());
    }

    @Test
    @DisplayName("测试根据告警级别自动@人")
    void testAutoAtByLevel() {
        // Given
        AlertMessage criticalAlert = AlertMessage.builder()
                .title("Critical告警")
                .content("系统严重错误")
                .level(AlertLevel.CRITICAL)
                .build();

        when(restTemplate.postForObject(anyString(), any(), any()))
                .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

        // When
        boolean result = dingTalkAlertService.sendAlert(criticalAlert);

        // Then
        assertThat(result).isTrue();
        // Critical级别应该自动@所有人
        verify(restTemplate, times(1)).postForObject(anyString(), any(), any());
    }
}
