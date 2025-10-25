package com.smartcampus.common.persistence.service.alert;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 企业微信告警服务
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 通过企业微信机器人发送告警消息
 */
@Slf4j
@Service
public class WechatAlertService implements AlertChannel {

    private final RestTemplate restTemplate;

    @Value("${alert.wechat.webhook:}")
    private String webhookUrl;

    @Value("${alert.wechat.enabled:false}")
    private Boolean enabled;

    /**
     * 构造器注入
     */
    public WechatAlertService(@Qualifier("alertRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void send(AlertMessage message) {
        send(message.getTitle(), message.getContent());
    }

    @Override
    public String getChannelType() {
        return "wechat";
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled) && webhookUrl != null && !webhookUrl.isEmpty();
    }

    /**
     * 发送企业微信告警
     *
     * @param title   告警标题
     * @param content 告警内容
     */
    public void send(String title, String content) {
        if (!enabled || webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("企业微信告警未配置或未启用");
            return;
        }

        try {
            // 构建企业微信消息（Markdown格式）
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "markdown");

            Map<String, String> markdown = new HashMap<>();
            markdown.put("content", buildMarkdownContent(title, content));

            message.put("markdown", markdown);

            // 发送HTTP请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(webhookUrl, request, Map.class);

            if (response != null && Integer.valueOf(0).equals(response.get("errcode"))) {
                log.info("企业微信告警发送成功: {}", title);
            } else {
                log.error("企业微信告警发送失败: {}", response);
            }
        } catch (Exception e) {
            log.error("发送企业微信告警失败", e);
            throw new RuntimeException("发送企业微信告警失败", e);
        }
    }

    /**
     * 构建Markdown格式的消息内容
     */
    private String buildMarkdownContent(String title, String content) {
        StringBuilder text = new StringBuilder();
        text.append("### <font color=\"warning\">").append(title).append("</font>\n");
        text.append(content).append("\n\n");
        text.append("> 系统: <font color=\"comment\">智慧校园管理系统</font>\n");
        text.append("> 时间: <font color=\"comment\">")
                .append(java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                .append("</font>");
        return text.toString();
    }
}
