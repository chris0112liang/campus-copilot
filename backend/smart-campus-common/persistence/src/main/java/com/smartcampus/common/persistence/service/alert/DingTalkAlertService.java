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
 * 钉钉告警服务
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 通过钉钉机器人发送告警消息
 */
@Slf4j
@Service
public class DingTalkAlertService implements AlertChannel {

    private final RestTemplate restTemplate;

    @Value("${alert.dingtalk.webhook:}")
    private String webhookUrl;

    @Value("${alert.dingtalk.secret:}")
    private String secret;

    @Value("${alert.dingtalk.enabled:false}")
    private Boolean enabled;

    /**
     * 构造器注入
     */
    public DingTalkAlertService(@Qualifier("alertRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void send(AlertMessage message) {
        send(message.getTitle(), message.getContent());
    }

    @Override
    public String getChannelType() {
        return "dingtalk";
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled) && webhookUrl != null && !webhookUrl.isEmpty();
    }

    /**
     * 发送钉钉告警
     *
     * @param title   告警标题
     * @param content 告警内容
     */
    public void send(String title, String content) {
        if (!enabled || webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("钉钉告警未配置或未启用");
            return;
        }

        try {
            // 构建钉钉消息（Markdown格式）
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "markdown");

            Map<String, String> markdown = new HashMap<>();
            markdown.put("title", title);
            markdown.put("text", buildMarkdownText(title, content));

            message.put("markdown", markdown);

            // 发送HTTP请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(message, headers);

            String url = webhookUrl;
            if (secret != null && !secret.isEmpty()) {
                // 如果配置了签名，则添加签名参数
                url = addSignature(webhookUrl, secret);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && Integer.valueOf(0).equals(response.get("errcode"))) {
                log.info("钉钉告警发送成功: {}", title);
            } else {
                log.error("钉钉告警发送失败: {}", response);
            }
        } catch (Exception e) {
            log.error("发送钉钉告警失败", e);
            throw new RuntimeException("发送钉钉告警失败", e);
        }
    }

    /**
     * 构建Markdown格式的消息内容
     */
    private String buildMarkdownText(String title, String content) {
        StringBuilder text = new StringBuilder();
        text.append("### ").append(title).append("\n\n");
        text.append(content).append("\n\n");
        text.append("> 时间: ").append(java.time.LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return text.toString();
    }

    /**
     * 添加签名参数（钉钉安全设置）
     */
    private String addSignature(String webhook, String secret) {
        try {
            Long timestamp = System.currentTimeMillis();
            String stringToSign = timestamp + "\n" + secret;

            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256"));
            byte[] signData = mac.doFinal(stringToSign.getBytes("UTF-8"));
            String sign = java.net.URLEncoder.encode(
                    java.util.Base64.getEncoder().encodeToString(signData), "UTF-8");

            return webhook + "&timestamp=" + timestamp + "&sign=" + sign;
        } catch (Exception e) {
            log.error("生成钉钉签名失败", e);
            return webhook;
        }
    }
}
