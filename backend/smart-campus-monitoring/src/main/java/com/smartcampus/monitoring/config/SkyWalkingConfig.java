package com.smartcampus.monitoring.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.UUID;

/**
 * SkyWalking配置
 * 
 * 链路追踪配置类，提供分布式调用链追踪能力
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "skywalking.agent")
public class SkyWalkingConfig {

    /**
     * 服务名称
     */
    private String serviceName = "smart-campus";

    /**
     * OAP后端地址
     */
    private String backendService = "127.0.0.1:11800";

    /**
     * 采样率（0-1）
     */
    private Integer samplingRate = 1;

    /**
     * 异常捕获开关
     */
    private Boolean exceptionCaptureEnabled = true;

    /**
     * 慢SQL检测阈值（毫秒）
     */
    private Long slowSqlThreshold = 3000L;

    @PostConstruct
    public void init() {
        log.info("==========================================================");
        log.info("SkyWalking配置初始化");
        log.info("服务名称: {}", serviceName);
        log.info("OAP后端地址: {}", backendService);
        log.info("采样率: {}%", samplingRate * 100);
        log.info("异常捕获: {}", exceptionCaptureEnabled ? "启用" : "禁用");
        log.info("慢SQL阈值: {}ms", slowSqlThreshold);
        log.info("==========================================================");
    }

    /**
     * 生成TraceId
     * 
     * @return TraceId
     */
    public String generateTraceId() {
        try {
            // 尝试获取SkyWalking的TraceId
            String skyWalkingTraceId = TraceContext.traceId();
            if (skyWalkingTraceId != null && !skyWalkingTraceId.isEmpty() 
                && !skyWalkingTraceId.equals("N/A")) {
                return skyWalkingTraceId;
            }
        } catch (Exception e) {
            log.debug("无法获取SkyWalking TraceId，使用UUID生成: {}", e.getMessage());
        }
        
        // 如果SkyWalking不可用，生成UUID作为TraceId
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 检查是否可以创建Span
     * 
     * @return true-可以创建，false-不可以
     */
    public boolean canCreateSpan() {
        // 简化实现：如果SkyWalking配置已启用，返回true
        return serviceName != null && !serviceName.isEmpty() 
            && backendService != null && !backendService.isEmpty();
    }

    /**
     * 检查异常捕获是否启用
     * 
     * @return true-启用，false-禁用
     */
    public boolean isExceptionCaptureEnabled() {
        return exceptionCaptureEnabled != null && exceptionCaptureEnabled;
    }
}
