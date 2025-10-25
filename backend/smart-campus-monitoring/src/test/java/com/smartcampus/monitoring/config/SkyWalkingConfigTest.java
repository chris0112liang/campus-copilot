package com.smartcampus.monitoring.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SkyWalking配置测试
 * 
 * TDD测试先行：验证SkyWalking链路追踪配置
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@SpringBootTest
@Import(MonitoringTestConfig.class)
@TestPropertySource(properties = {
    "skywalking.agent.service-name=smart-campus-test",
    "skywalking.agent.backend-service=127.0.0.1:11800",
    "skywalking.agent.sampling-rate=1"
})
@DisplayName("SkyWalking配置测试（TDD）")
class SkyWalkingConfigTest {

    @Autowired(required = false)
    private SkyWalkingConfig skyWalkingConfig;

    @Test
    @DisplayName("测试1: 验证SkyWalking配置Bean创建")
    void testSkyWalkingConfigBeanCreated() {
        // Given: 配置了SkyWalking属性
        // When: Spring容器启动
        // Then: SkyWalkingConfig Bean应该被创建
        assertNotNull(skyWalkingConfig, "SkyWalkingConfig Bean应该被创建");
    }

    @Test
    @DisplayName("测试2: 验证服务名称配置")
    void testServiceNameConfiguration() {
        // Given: 配置了服务名称
        // When: 获取服务名称
        String serviceName = skyWalkingConfig != null ? skyWalkingConfig.getServiceName() : null;
        
        // Then: 服务名称应该正确
        assertNotNull(serviceName, "服务名称不应为空");
        assertEquals("smart-campus-test", serviceName, "服务名称应该为smart-campus-test");
    }

    @Test
    @DisplayName("测试3: 验证OAP后端地址配置")
    void testCollectorBackendServices() {
        // Given: 配置了OAP后端地址
        // When: 获取后端地址
        String backendService = skyWalkingConfig != null ? skyWalkingConfig.getBackendService() : null;
        
        // Then: 后端地址应该正确
        assertNotNull(backendService, "OAP后端地址不应为空");
        assertEquals("127.0.0.1:11800", backendService, "OAP后端地址应该为127.0.0.1:11800");
    }

    @Test
    @DisplayName("测试4: 验证采样率配置")
    void testSamplingRate() {
        // Given: 配置了采样率为1（100%）
        // When: 获取采样率
        Integer samplingRate = skyWalkingConfig != null ? skyWalkingConfig.getSamplingRate() : null;
        
        // Then: 采样率应该为1
        assertNotNull(samplingRate, "采样率不应为空");
        assertEquals(1, samplingRate, "采样率应该为1（100%）");
        assertTrue(samplingRate >= 0 && samplingRate <= 1, "采样率应该在0-1之间");
    }

    @Test
    @DisplayName("测试5: 验证TraceId生成")
    void testTraceIdGeneration() {
        // Given: SkyWalking已配置
        // When: 生成TraceId
        String traceId = skyWalkingConfig != null ? skyWalkingConfig.generateTraceId() : null;
        
        // Then: TraceId应该被成功生成
        assertNotNull(traceId, "TraceId不应为空");
        assertFalse(traceId.isEmpty(), "TraceId不应为空字符串");
        assertTrue(traceId.length() > 10, "TraceId长度应该大于10");
    }

    @Test
    @DisplayName("测试6: 验证Span创建")
    void testSpanCreation() {
        // Given: SkyWalking已配置
        // When: 创建一个Span
        boolean spanCreated = skyWalkingConfig != null && skyWalkingConfig.canCreateSpan();
        
        // Then: Span应该可以被创建
        assertTrue(spanCreated, "Span应该可以被创建");
    }

    @Test
    @DisplayName("测试7: 验证异常捕获配置")
    void testExceptionCapture() {
        // Given: SkyWalking已配置
        // When: 检查异常捕获是否启用
        boolean exceptionCaptureEnabled = skyWalkingConfig != null 
            && skyWalkingConfig.isExceptionCaptureEnabled();
        
        // Then: 异常捕获应该被启用
        assertTrue(exceptionCaptureEnabled, "异常捕获应该被启用");
    }

    @Test
    @DisplayName("测试8: 验证慢SQL检测配置")
    void testSlowSQLDetection() {
        // Given: SkyWalking已配置
        // When: 检查慢SQL检测阈值
        Long slowSqlThreshold = skyWalkingConfig != null 
            ? skyWalkingConfig.getSlowSqlThreshold() 
            : null;
        
        // Then: 慢SQL阈值应该被正确配置
        assertNotNull(slowSqlThreshold, "慢SQL检测阈值不应为空");
        assertTrue(slowSqlThreshold > 0, "慢SQL检测阈值应该大于0");
        assertTrue(slowSqlThreshold <= 5000, "慢SQL检测阈值应该<=5000ms（5秒）");
    }
}
