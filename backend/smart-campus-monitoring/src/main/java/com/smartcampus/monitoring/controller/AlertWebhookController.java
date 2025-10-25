package com.smartcampus.monitoring.controller;

import com.smartcampus.monitoring.dto.AlertMessage;
import com.smartcampus.monitoring.dto.PrometheusAlert;
import com.smartcampus.monitoring.enums.AlertLevel;
import com.smartcampus.monitoring.service.DingTalkAlertService;
import com.smartcampus.monitoring.config.AlertPolicyConfig.AlertPolicyProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 告警Webhook接收控制器
 * 接收Prometheus/AlertManager的告警推送，转发到钉钉
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@RestController
@RequestMapping("/api/monitoring/alert")
@RequiredArgsConstructor
@Tag(name = "告警管理", description = "监控告警相关接口")
public class AlertWebhookController {

    private final DingTalkAlertService dingTalkAlertService;
    private final AlertPolicyProperties policy;

    /**
     * 接收Prometheus/AlertManager告警
     */
    @PostMapping("/dingtalk")
    @Operation(summary = "接收Prometheus告警并转发到钉钉")
    public ResponseEntity<String> receivePrometheusAlert(@RequestBody PrometheusAlert prometheusAlert) {
        log.info("收到Prometheus告警: {}", prometheusAlert);

        try {
            // 转换为钉钉告警消息并发送
            List<PrometheusAlert.Alert> alerts = prometheusAlert.getAlerts();
            for (PrometheusAlert.Alert alert : alerts) {
                AlertMessage message = convertToAlertMessage(alert);
                applyMentionPolicy(alert, message);
                dingTalkAlertService.sendMarkdownAlert(message);
            }

            return ResponseEntity.ok("告警处理成功");
        } catch (Exception e) {
            log.error("处理Prometheus告警失败", e);
            return ResponseEntity.status(500).body("告警处理失败: " + e.getMessage());
        }
    }

    /**
     * 测试告警发送
     */
    @PostMapping("/test")
    @Operation(summary = "测试告警发送")
    public ResponseEntity<String> testAlert(@RequestParam(defaultValue = "warning") String level) {
        AlertMessage testAlert = AlertMessage.builder()
                .title("监控系统测试告警")
                .content("这是一条测试告警消息，用于验证告警系统是否正常工作")
                .level(AlertLevel.valueOf(level.toUpperCase()))
                .source("smart-campus-monitoring")
                .metricName("test_metric")
                .threshold("100")
                .currentValue("150")
                .build();

        boolean success = dingTalkAlertService.sendMarkdownAlert(testAlert);
        if (success) {
            return ResponseEntity.ok("测试告警发送成功");
        } else {
            return ResponseEntity.status(500).body("测试告警发送失败");
        }
    }

    /**
     * 将Prometheus告警转换为钉钉告警消息
     */
    private AlertMessage convertToAlertMessage(PrometheusAlert.Alert alert) {
        // 解析告警级别
        AlertLevel level = parseAlertLevel(alert.getLabels().get("severity"));

        // 构建告警消息
        return AlertMessage.builder()
                .title(alert.getLabels().get("alertname"))
                .content(buildAlertContent(alert))
                .level(level)
                .source(alert.getLabels().get("instance"))
                .metricName(alert.getLabels().get("alertname"))
                .alertTime(LocalDateTime.now())
                .build();
    }

    /**
     * 根据配置策略应用@人策略（按环境/服务/URI/告警名动态）
     */
    private void applyMentionPolicy(PrometheusAlert.Alert alert, AlertMessage msg) {
        if (policy == null || policy.getRules() == null) return;
        String env = value(alert.getLabels().get("environment"));
        String app = value(alert.getLabels().get("application"));
        String uri = value(alert.getLabels().get("uri"));
        String name = value(alert.getLabels().get("alertname"));
        for (AlertPolicyProperties.Rule r : policy.getRules()) {
            AlertPolicyProperties.When w = r.getWhen();
            if (match(env, w.getEnvironment()) && match(app, w.getApplication()) && match(uri, w.getUri()) && match(name, w.getAlertname())) {
                msg.setAtAll(r.isAtAll());
                if (r.getAtMobiles() != null && !r.getAtMobiles().isEmpty()) {
                    msg.setAtMobiles(r.getAtMobiles().toArray(new String[0]));
                }
                return; // 命中首条规则即应用
            }
        }
    }

    private boolean match(String val, String pattern) {
        if (pattern == null || pattern.isEmpty()) return true;
        if (val == null) return false;
        try {
            return val.matches(pattern);
        } catch (Exception e) {
            return val.equals(pattern);
        }
    }

    private String value(String s) { return s == null ? "" : s; }

    /**
     * 构建告警内容
     */
    private String buildAlertContent(PrometheusAlert.Alert alert) {
        StringBuilder content = new StringBuilder();
        
        // 告警描述
        String description = alert.getAnnotations().get("description");
        if (description != null) {
            content.append(description).append("\n\n");
        }

        // 告警详情
        content.append("**告警详情**:\n");
        content.append("- **状态**: ").append(alert.getStatus()).append("\n");
        content.append("- **开始时间**: ").append(alert.getStartsAt()).append("\n");

        // 标签信息
        content.append("\n**标签信息**:\n");
        alert.getLabels().forEach((key, value) -> 
            content.append("- **").append(key).append("**: ").append(value).append("\n")
        );

        return content.toString();
    }

    /**
     * 解析告警级别
     */
    private AlertLevel parseAlertLevel(String severity) {
        if (severity == null) {
            return AlertLevel.INFO;
        }
        
        switch (severity.toLowerCase()) {
            case "critical":
                return AlertLevel.CRITICAL;
            case "error":
                return AlertLevel.ERROR;
            case "warning":
                return AlertLevel.WARNING;
            default:
                return AlertLevel.INFO;
        }
    }
}
