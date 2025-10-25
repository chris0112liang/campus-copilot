package com.smartcampus.monitoring.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prometheus配置测试
 * 
 * TDD测试先行：验证Prometheus指标监控配置
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@SpringBootTest
@Import(MonitoringTestConfig.class)
@TestPropertySource(locations = "classpath:application-test.yml")
@DisplayName("Prometheus配置测试（TDD）")
class PrometheusConfigTest {

    @Autowired(required = false)
    private MeterRegistry meterRegistry;

    @Autowired(required = false)
    private PrometheusConfig prometheusConfig;

    @Test
    @DisplayName("测试1: 验证Prometheus配置Bean创建")
    void testPrometheusConfigBeanCreated() {
        // Given: 配置了Prometheus属性
        // When: Spring容器启动
        // Then: PrometheusConfig Bean应该被创建
        assertNotNull(prometheusConfig, "PrometheusConfig Bean应该被创建");
    }

    @Test
    @DisplayName("测试2: 验证MeterRegistry注册")
    void testMeterRegistryRegistered() {
        // Given: Micrometer已配置
        // When: Spring容器启动
        // Then: MeterRegistry应该被注册
        assertNotNull(meterRegistry, "MeterRegistry应该被注册");
    }

    @Test
    @DisplayName("测试3: 验证JVM指标注册")
    void testJvmMetricsRegistered() {
        // Given: JVM指标配置已启用
        // When: 检查JVM指标
        // Then: 应该存在JVM相关指标
        assertNotNull(meterRegistry, "MeterRegistry不应为空");
        
        // 检查是否有JVM内存指标
        boolean hasJvmMetrics = meterRegistry.getMeters().stream()
            .anyMatch(meter -> meter.getId().getName().startsWith("jvm."));
        
        assertTrue(hasJvmMetrics, "应该存在JVM相关指标");
    }

    @Test
    @DisplayName("测试4: 验证自定义计数器创建")
    void testCustomMetricsCounter() {
        // Given: MeterRegistry已注册
        // When: 创建自定义计数器
        Counter counter = Counter.builder("test.counter")
            .description("测试计数器")
            .tag("type", "test")
            .register(meterRegistry);
        
        // Then: 计数器应该被成功创建并可用
        assertNotNull(counter, "计数器应该被成功创建");
        
        counter.increment();
        assertEquals(1.0, counter.count(), "计数器应该递增到1");
        
        counter.increment(5);
        assertEquals(6.0, counter.count(), "计数器应该递增到6");
    }

    @Test
    @DisplayName("测试5: 验证自定义仪表盘创建")
    void testCustomMetricsGauge() {
        // Given: MeterRegistry已注册
        // When: 创建自定义仪表盘
        double[] value = {42.0};
        Gauge gauge = Gauge.builder("test.gauge", value, v -> v[0])
            .description("测试仪表盘")
            .tag("type", "test")
            .register(meterRegistry);
        
        // Then: 仪表盘应该被成功创建并可用
        assertNotNull(gauge, "仪表盘应该被成功创建");
        assertEquals(42.0, gauge.value(), "仪表盘初始值应该为42");
        
        value[0] = 100.0;
        assertEquals(100.0, gauge.value(), "仪表盘值应该更新为100");
    }

    @Test
    @DisplayName("测试6: 验证指标标签功能")
    void testMetricsTags() {
        // Given: MeterRegistry已注册
        // When: 创建带标签的指标
        Counter counter = Counter.builder("test.tagged.counter")
            .description("带标签的计数器")
            .tag("application", "smart-campus")
            .tag("environment", "test")
            .register(meterRegistry);
        
        // Then: 指标应该包含正确的标签
        assertNotNull(counter, "带标签的计数器应该被创建");
        
        String[] tags = counter.getId().getTags().stream()
            .map(tag -> tag.getKey() + "=" + tag.getValue())
            .toArray(String[]::new);
        
        assertTrue(tags.length >= 2, "应该至少有2个标签");
    }
}
