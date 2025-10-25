package com.smartcampus.monitoring.controller;

import com.smartcampus.monitoring.alert.DingTalkAlertSender;
import com.smartcampus.monitoring.config.SkyWalkingConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

/**
 * 监控API控制器
 * 
 * 提供监控健康检查和测试告警功能
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
@Tag(name = "监控管理", description = "监控健康检查和告警测试")
public class MonitoringController {

    private final SkyWalkingConfig skyWalkingConfig;
    private final DingTalkAlertSender dingTalkAlertSender;

    /**
     * 健康检查
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查监控系统各组件状态")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("timestamp", System.currentTimeMillis());
        
        // SkyWalking状态
        Map<String, Object> skyWalking = new HashMap<>();
        skyWalking.put("serviceName", skyWalkingConfig.getServiceName());
        skyWalking.put("backendService", skyWalkingConfig.getBackendService());
        skyWalking.put("canCreateSpan", skyWalkingConfig.canCreateSpan());
        result.put("skyWalking", skyWalking);
        
        // 钉钉告警状态
        Map<String, Object> dingTalk = new HashMap<>();
        dingTalk.put("webhook", dingTalkAlertSender.getWebhook() != null 
            && !dingTalkAlertSender.getWebhook().isEmpty() ? "已配置" : "未配置");
        result.put("dingTalk", dingTalk);
        
        // Prometheus状态
        Map<String, Object> prometheus = new HashMap<>();
        prometheus.put("enabled", true);
        prometheus.put("endpoint", "/actuator/prometheus");
        result.put("prometheus", prometheus);
        
        log.info("监控健康检查完成");
        return result;
    }

    /**
     * 测试告警
     * 
     * @param title 告警标题
     * @param content 告警内容
     * @return 发送结果
     */
    @PostMapping("/test-alert")
    @Operation(summary = "测试告警", description = "发送一条测试告警到钉钉")
    public Map<String, Object> testAlert(
        @RequestParam(required = false, defaultValue = "测试告警") String title,
        @RequestParam(required = false, defaultValue = "这是一条测试告警消息") String content
    ) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 发送告警
            boolean sent = dingTalkAlertSender.sendAlert(title, content);
            
            result.put("success", sent);
            result.put("title", title);
            result.put("content", content);
            result.put("message", sent ? "告警发送成功" : "告警发送失败");
            
            log.info("测试告警发送：{} - 结果：{}", title, sent ? "成功" : "失败");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "告警发送异常：" + e.getMessage());
            log.error("测试告警发送失败", e);
        }
        
        return result;
    }
}
