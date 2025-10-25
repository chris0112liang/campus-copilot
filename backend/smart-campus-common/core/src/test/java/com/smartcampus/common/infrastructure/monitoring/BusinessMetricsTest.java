package com.smartcampus.common.infrastructure.monitoring;

import com.smartcampus.common.core.annotation.BusinessMetric;
import com.smartcampus.common.core.aspect.BusinessMetricAspect;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.stereotype.Service;

import static org.assertj.core.api.Assertions.*;

/**
 * 业务指标测试类（Mock单元测试）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 测试Micrometer业务指标功能
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("业务指标测试")
class BusinessMetricsTest {

    private MeterRegistry meterRegistry;
    private TestBusinessService testBusinessService;

    @BeforeEach
    void setUp() {
        // 使用SimpleMeterRegistry（内存实现）并为业务服务织入指标切面
        meterRegistry = new SimpleMeterRegistry();
        BusinessMetricAspect aspect = new BusinessMetricAspect(meterRegistry);
        AspectJProxyFactory factory = new AspectJProxyFactory(new TestBusinessService());
        factory.addAspect(aspect);
        testBusinessService = factory.getProxy();
    }

    @Test
    @DisplayName("测试1: Counter计数器指标")
    void testCounterMetric() {
        // Given: 手动注册Counter
        Counter counter = meterRegistry.counter("business.test.counter");
        double initialCount = counter.count();

        // When: 增加计数
        counter.increment();
        counter.increment();

        // Then: 计数应该增加2
        assertThat(counter.count()).isEqualTo(initialCount + 2);
        assertThat(counter.count()).isGreaterThan(initialCount);
    }

    @Test
    @DisplayName("测试2: Timer计时器指标")
    void testTimerMetric() {
        // Given: 手动注册Timer
        Timer timer = meterRegistry.timer("business.test.timer");

        // When: 记录一次耗时
        timer.record(() -> {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        // Then: 应该记录耗时
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);
        assertThat(timer.totalTime(java.util.concurrent.TimeUnit.MILLISECONDS)).isGreaterThan(0);
    }

    @Test
    @DisplayName("测试3: 自定义标签")
    void testCustomTags() {
        // Given: 手动注册带标签的Counter
        Counter counter = meterRegistry.counter("business.test.tagged",
                "module", "edu",
                "action", "select");

        // When: 增加计数
        counter.increment();

        // Then: 应该能通过标签查找指标
        Counter found = meterRegistry.find("business.test.tagged")
                .tag("module", "edu")
                .counter();
        assertThat(found).isNotNull();
        assertThat(found.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("测试4: 切面拦截@BusinessMetric并记录指标")
    void testAspectRecordsMetrics() {
        // When: 调用被@BusinessMetric标注的方法
        testBusinessService.doSomethingWithCounter();
        testBusinessService.doSomethingWithTimer();
        testBusinessService.doSomethingWithTags();

        // Then: 指标应由切面正确记录
        Counter counter = meterRegistry.find("business.test.counter").counter();
        assertThat(counter).isNotNull();
        assertThat(counter.count()).isGreaterThanOrEqualTo(1);

        Timer timer = meterRegistry.find("business.test.timer").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isEqualTo(1);

        Counter tagged = meterRegistry.find("business.test.tagged")
                .tag("module", "edu")
                .tag("action", "select")
                .counter();
        assertThat(tagged).isNotNull();
        assertThat(tagged.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("测试5: 网关指标命名规范（ApiKey/HMAC/RateLimit）")
    void testGatewayMetricNames() {
        // ApiKey 成功/失败
        meterRegistry.counter("smartcampus.gateway.apikey.success", "method", "GET", "uri", "/api/test").increment();
        meterRegistry.counter("smartcampus.gateway.apikey.failure", "method", "GET", "uri", "/api/test", "reason", "forbidden").increment();

        // HMAC 成功/失败
        meterRegistry.counter("smartcampus.gateway.hmac.success", "method", "GET", "uri", "/api/test").increment();
        meterRegistry.counter("smartcampus.gateway.hmac.failure", "method", "GET", "uri", "/api/test", "reason", "mismatch").increment();

        // 限流 允许/阻断
        meterRegistry.counter("smartcampus.gateway.ratelimit.allowed", "method", "GET", "uri", "/api/test", "type", "IP").increment();
        meterRegistry.counter("smartcampus.gateway.ratelimit.blocked", "method", "GET", "uri", "/api/test", "type", "API_KEY").increment();

        // 断言可被查找
        assertThat(meterRegistry.find("smartcampus.gateway.apikey.success").counter()).isNotNull();
        assertThat(meterRegistry.find("smartcampus.gateway.apikey.failure").tag("reason", "forbidden").counter()).isNotNull();
        assertThat(meterRegistry.find("smartcampus.gateway.hmac.success").counter()).isNotNull();
        assertThat(meterRegistry.find("smartcampus.gateway.hmac.failure").tag("reason", "mismatch").counter()).isNotNull();
        assertThat(meterRegistry.find("smartcampus.gateway.ratelimit.allowed").tag("type", "IP").counter()).isNotNull();
        assertThat(meterRegistry.find("smartcampus.gateway.ratelimit.blocked").tag("type", "API_KEY").counter()).isNotNull();
    }

    /**
     * 测试用的业务服务
     */
    @Service
    static class TestBusinessService {

        @BusinessMetric(
                name = "business.test.counter",
                description = "测试计数器",
                type = BusinessMetric.MetricType.COUNTER
        )
        public void doSomethingWithCounter() {
            // 模拟业务逻辑
        }

        @BusinessMetric(
                name = "business.test.timer",
                description = "测试计时器",
                type = BusinessMetric.MetricType.TIMER
        )
        public void doSomethingWithTimer() {
            // 模拟业务逻辑
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @BusinessMetric(
                name = "business.test.tagged",
                description = "测试带标签的指标",
                type = BusinessMetric.MetricType.COUNTER,
                tags = {"module", "edu", "action", "select"}
        )
        public void doSomethingWithTags() {
            // 模拟业务逻辑
        }
    }
}
