package com.smartcampus.monitoring.service;

import com.smartcampus.monitoring.dto.AlertMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 钉钉告警服务
 * 实现钉钉机器人告警通知功能
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service("monitoringDingTalkAlertService")
public class DingTalkAlertService {

    private final RestTemplate restTemplate;
    private final String webhookUrl;
    private final boolean enabled;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DingTalkAlertService(
            RestTemplate restTemplate,
            @Value("${dingtalk.webhook:}") String webhookUrl,
            @Value("${dingtalk.enabled:false}") boolean enabled) {
        if (enabled && (webhookUrl == null || webhookUrl.trim().isEmpty())) {
            throw new IllegalArgumentException("钉钉告警已启用但Webhook URL不能为空");
        }
        this.restTemplate = restTemplate;
        this.webhookUrl = webhookUrl;
        this.enabled = enabled;
        log.info("钉钉告警服务初始化完成, 启用状态: {}", enabled);
    }

    /**
     * 发送文本格式告警
     */
    public boolean sendAlert(AlertMessage alert) {
        if (!enabled) {
            log.debug("钉钉告警已禁用，跳过发送");
            return false;
        }

        try {
            Map<String, Object> message = buildTextMessage(alert);
            String response = restTemplate.postForObject(webhookUrl, message, String.class);
            log.info("钉钉告警发送成功: {}, 响应: {}", alert.getTitle(), response);
            return true;
        } catch (Exception e) {
            log.error("发送钉钉告警失败: {}", alert.getTitle(), e);
            return false;
        }
    }

    /**
     * 发送Markdown格式告警
     */
    public boolean sendMarkdownAlert(AlertMessage alert) {
        if (!enabled) {
            log.debug("钉钉告警已禁用，跳过发送");
            return false;
        }

        try {
            Map<String, Object> message = buildMarkdownMessage(alert);
            String response = restTemplate.postForObject(webhookUrl, message, String.class);
            log.info("钉钉Markdown告警发送成功: {}, 响应: {}", alert.getTitle(), response);
            return true;
        } catch (Exception e) {
            log.error("发送钉钉Markdown告警失败: {}", alert.getTitle(), e);
            return false;
        }
    }

    /**
     * 构建文本消息
     */
    private Map<String, Object> buildTextMessage(AlertMessage alert) {
        Map<String, Object> message = new HashMap<>();
        message.put("msgtype", "text");

        Map<String, Object> text = new HashMap<>();
        String content = buildAlertContent(alert);
        text.put("content", content);
        message.put("text", text);

        // 设置@人信息
        Map<String, Object> at = buildAtInfo(alert);
        message.put("at", at);

        return message;
    }

    /**
     * 构建Markdown消息
     */
    private Map<String, Object> buildMarkdownMessage(AlertMessage alert) {
        Map<String, Object> message = new HashMap<>();
        message.put("msgtype", "markdown");

        Map<String, Object> markdown = new HashMap<>();
        markdown.put("title", alert.getLevel().getIcon() + " " + alert.getTitle());

        String content = buildMarkdownContent(alert);
        markdown.put("text", content);
        message.put("markdown", markdown);

        // 设置@人信息
        Map<String, Object> at = buildAtInfo(alert);
        message.put("at", at);

        return message;
    }

    /**
     * 构建告警内容
     */
    private String buildAlertContent(AlertMessage alert) {
        StringBuilder content = new StringBuilder();
        content.append(alert.getLevel().getIcon()).append(" ").append(alert.getTitle()).append("\n\n");
        content.append("级别: ").append(alert.getLevel().getName()).append("\n");
        content.append("时间: ").append(alert.getAlertTime().format(TIME_FORMATTER)).append("\n");

        if (alert.getSource() != null) {
            content.append("来源: ").append(alert.getSource()).append("\n");
        }
        if (alert.getMetricName() != null) {
            content.append("指标: ").append(alert.getMetricName()).append("\n");
        }
        if (alert.getThreshold() != null) {
            content.append("阈值: ").append(alert.getThreshold()).append("\n");
        }
        if (alert.getCurrentValue() != null) {
            content.append("当前值: ").append(alert.getCurrentValue()).append("\n");
        }

        content.append("\n详情: ").append(alert.getContent());

        return content.toString();
    }

    /**
     * 构建Markdown格式内容
     */
    private String buildMarkdownContent(AlertMessage alert) {
        StringBuilder content = new StringBuilder();
        content.append("### ").append(alert.getLevel().getIcon()).append(" ").append(alert.getTitle()).append("\n\n");
        content.append("**级别**: ").append(alert.getLevel().getName()).append("  \n");
        content.append("**时间**: ").append(alert.getAlertTime().format(TIME_FORMATTER)).append("  \n");

        if (alert.getSource() != null) {
            content.append("**来源**: ").append(alert.getSource()).append("  \n");
        }
        if (alert.getMetricName() != null) {
            content.append("**指标**: ").append(alert.getMetricName()).append("  \n");
        }
        if (alert.getThreshold() != null) {
            content.append("**阈值**: ").append(alert.getThreshold()).append("  \n");
        }
        if (alert.getCurrentValue() != null) {
            content.append("**当前值**: ").append(alert.getCurrentValue()).append("  \n");
        }

        content.append("\n---\n\n");
        content.append(alert.getContent());

        return content.toString();
    }

    /**
     * 构建@人信息
     */
    private Map<String, Object> buildAtInfo(AlertMessage alert) {
        Map<String, Object> at = new HashMap<>();

        // Critical级别自动@所有人
        boolean atAll = alert.isAtAll() || alert.getLevel().shouldAtAll();
        at.put("isAtAll", atAll);

        // @指定手机号
        if (alert.getAtMobiles() != null && alert.getAtMobiles().length > 0) {
            at.put("atMobiles", alert.getAtMobiles());
        }

        return at;
    }
}
