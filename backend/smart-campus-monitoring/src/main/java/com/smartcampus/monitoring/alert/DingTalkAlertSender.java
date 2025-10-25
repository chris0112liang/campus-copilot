package com.smartcampus.monitoring.alert;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 钉钉告警发送器
 * 
 * 通过钉钉Webhook发送告警消息
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Component
public class DingTalkAlertSender {

    @Value("${dingtalk.webhook:}")
    private String webhook;

    @Value("${dingtalk.enabled:false}")
    private Boolean enabled;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public DingTalkAlertSender() {
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        log.info("==========================================================");
        log.info("钉钉告警配置初始化");
        log.info("Webhook: {}", webhook != null && !webhook.isEmpty() ? "已配置" : "未配置");
        log.info("告警开关: {}", enabled ? "启用" : "禁用");
        log.info("==========================================================");
    }

    /**
     * 获取Webhook地址
     * 
     * @return Webhook地址
     */
    public String getWebhook() {
        return webhook;
    }

    /**
     * 格式化告警消息
     * 
     * @param title 标题
     * @param content 内容
     * @return 格式化后的消息
     */
    public String formatMessage(String title, String content) {
        String timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        return String.format(
            "【告警通知】\n" +
            "标题：%s\n" +
            "内容：%s\n" +
            "时间：%s\n" +
            "系统：智慧校园管理系统",
            title, content, timestamp
        );
    }

    /**
     * 发送告警
     * 
     * @param title 标题
     * @param content 内容
     * @return true-发送成功，false-发送失败
     */
    public boolean sendAlert(String title, String content) {
        // 如果未启用，直接返回true（测试模式）
        if (enabled == null || !enabled) {
            log.info("告警未启用，跳过发送：{} - {}", title, content);
            return true;
        }

        // 检查Webhook配置
        if (webhook == null || webhook.isEmpty()) {
            log.warn("Webhook未配置，无法发送告警");
            return false;
        }

        try {
            // 格式化消息
            String message = formatMessage(title, content);
            
            // 构建钉钉消息JSON
            Map<String, Object> data = new HashMap<>();
            data.put("msgtype", "text");
            Map<String, String> text = new HashMap<>();
            text.put("content", message);
            data.put("text", text);

            String json = objectMapper.writeValueAsString(data);

            // 发送HTTP请求
            RequestBody body = RequestBody.create(
                json,
                MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                .url(webhook)
                .post(body)
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    log.info("告警发送成功：{}", title);
                    return true;
                } else {
                    log.error("告警发送失败：{}, HTTP状态码：{}", title, response.code());
                    return false;
                }
            }

        } catch (IOException e) {
            log.error("告警发送异常：{} - {}", title, e.getMessage());
            return false;
        }
    }

    /**
     * 发送CPU告警
     * 
     * @param usage CPU使用率
     * @return 发送结果
     */
    public boolean sendCpuAlert(double usage) {
        String title = "CPU使用率过高";
        String content = String.format("当前CPU使用率：%.2f%%，超过阈值80%%", usage * 100);
        return sendAlert(title, content);
    }

    /**
     * 发送内存告警
     * 
     * @param usage 内存使用率
     * @return 发送结果
     */
    public boolean sendMemoryAlert(double usage) {
        String title = "内存使用率过高";
        String content = String.format("当前内存使用率：%.2f%%，超过阈值85%%", usage * 100);
        return sendAlert(title, content);
    }

    /**
     * 发送API错误率告警
     * 
     * @param errorRate 错误率
     * @return 发送结果
     */
    public boolean sendApiErrorRateAlert(double errorRate) {
        String title = "API错误率过高";
        String content = String.format("当前API错误率：%.2f%%，超过阈值5%%", errorRate * 100);
        return sendAlert(title, content);
    }

    /**
     * 发送服务下线告警
     * 
     * @param serviceName 服务名称
     * @return 发送结果
     */
    public boolean sendServiceDownAlert(String serviceName) {
        String title = "服务下线告警";
        String content = String.format("服务【%s】已下线，请立即检查", serviceName);
        return sendAlert(title, content);
    }
}
