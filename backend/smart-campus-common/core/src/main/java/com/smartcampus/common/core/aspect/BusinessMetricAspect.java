package com.smartcampus.common.core.aspect;

import com.smartcampus.common.core.annotation.BusinessMetric;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 业务指标AOP切面
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 自动记录标注了@BusinessMetric注解的方法的业务指标
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class BusinessMetricAspect {

    private final MeterRegistry meterRegistry;

    /**
     * 环绕通知，处理@BusinessMetric注解
     */
    @Around("@annotation(businessMetric)")
    public Object recordMetric(ProceedingJoinPoint point, BusinessMetric businessMetric) throws Throwable {
        String metricName = businessMetric.name();
        BusinessMetric.MetricType type = businessMetric.type();

        try {
            switch (type) {
                case COUNTER:
                    return recordCounter(point, businessMetric);
                case TIMER:
                    return recordTimer(point, businessMetric);
                case GAUGE:
                    return recordGauge(point, businessMetric);
                case SUMMARY:
                    return recordSummary(point, businessMetric);
                default:
                    log.warn("未知的指标类型: {}", type);
                    return point.proceed();
            }
        } catch (Exception e) {
            log.error("记录业务指标失败: {}", metricName, e);
            // 不影响业务执行
            throw e;
        }
    }

    /**
     * 记录计数器指标
     */
    private Object recordCounter(ProceedingJoinPoint point, BusinessMetric businessMetric) throws Throwable {
        // 执行方法
        Object result = point.proceed();

        // 增加计数
        Counter counter = Counter.builder(businessMetric.name())
                .description(businessMetric.description())
                .tags(parseTags(businessMetric.tags()))
                .register(meterRegistry);

        counter.increment();

        log.debug("业务指标记录: {} - Counter incremented", businessMetric.name());

        return result;
    }

    /**
     * 记录计时器指标
     */
    private Object recordTimer(ProceedingJoinPoint point, BusinessMetric businessMetric) throws Throwable {
        long startTime = System.nanoTime();

        try {
            // 执行方法
            return point.proceed();
        } finally {
            long endTime = System.nanoTime();
            long duration = endTime - startTime;

            // 记录耗时
            Timer timer = Timer.builder(businessMetric.name())
                    .description(businessMetric.description())
                    .tags(parseTags(businessMetric.tags()))
                    .register(meterRegistry);

            timer.record(duration, TimeUnit.NANOSECONDS);

            log.debug("业务指标记录: {} - Timer recorded {}ms",
                    businessMetric.name(), TimeUnit.NANOSECONDS.toMillis(duration));
        }
    }

    /**
     * 记录Gauge指标（测量瞬时值）
     * 
     * Gauge适用场景：
     * - 队列长度
     * - 在线用户数
     * - 内存使用量
     * - 连接池大小
     */
    private Object recordGauge(ProceedingJoinPoint point, BusinessMetric businessMetric) throws Throwable {
        // 执行方法获取返回值
        Object result = point.proceed();

        try {
            // 如果返回值是数字，注册为Gauge
            if (result instanceof Number) {
                Number value = (Number) result;
                
                // 使用AtomicReference持有最新的值
                AtomicReference<Number> valueHolder = new AtomicReference<>(value);
                
                // 注册Gauge，使用valueHolder作为观察对象
                Gauge.builder(businessMetric.name(), valueHolder, ref -> ref.get().doubleValue())
                    .description(businessMetric.description())
                    .tags(parseTags(businessMetric.tags()))
                    .register(meterRegistry);

                log.debug("业务指标记录: {} - Gauge registered with value {}",
                        businessMetric.name(), value);
            } else {
                log.warn("Gauge指标的返回值必须是Number类型，但实际是: {}",
                        result != null ? result.getClass().getName() : "null");
            }
        } catch (Exception e) {
            log.error("记录Gauge指标失败", e);
        }

        return result;
    }

    /**
     * 记录Summary指标（分布摘要）
     * 
     * Summary适用场景：
     * - 请求大小分布
     * - 响应数据大小分布
     * - 批处理数量分布
     */
    private Object recordSummary(ProceedingJoinPoint point, BusinessMetric businessMetric) throws Throwable {
        // 执行方法获取返回值
        Object result = point.proceed();

        try {
            // 如果返回值是数字，记录到DistributionSummary
            if (result instanceof Number) {
                Number value = (Number) result;
                
                // 使用DistributionSummary.builder()注册并记录值
                DistributionSummary summary = DistributionSummary.builder(businessMetric.name())
                    .description(businessMetric.description())
                    .tags(parseTags(businessMetric.tags()))
                    .register(meterRegistry);
                
                summary.record(value.doubleValue());

                log.debug("业务指标记录: {} - Summary recorded with value {}",
                        businessMetric.name(), value);
            } else {
                log.warn("Summary指标的返回值必须是Number类型，但实际是: {}",
                        result != null ? result.getClass().getName() : "null");
            }
        } catch (Exception e) {
            log.error("记录Summary指标失败", e);
        }

        return result;
    }

    /**
     * 解析标签数组
     */
    private String[] parseTags(String[] tags) {
        if (tags == null || tags.length == 0) {
            return new String[0];
        }
        return tags;
    }
}
