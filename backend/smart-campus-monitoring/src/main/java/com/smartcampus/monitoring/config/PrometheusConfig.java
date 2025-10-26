package com.smartcampus.monitoring.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.binder.system.UptimeMetrics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Prometheus配置
 * 
 * 指标监控配置类，提供JVM、系统、业务指标监控能力
 * 
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Configuration("monitoringPrometheusConfig")
public class PrometheusConfig {

    @PostConstruct
    public void init() {
        log.info("==========================================================");
        log.info("Prometheus配置初始化");
        log.info("指标监控: 已启用");
        log.info("JVM指标: 已启用");
        log.info("系统指标: 已启用");
        log.info("==========================================================");
    }

    /**
     * 配置通用标签
     * 
     * @return MeterRegistry定制器
     */
    @Bean("prometheusMetricsCommonTags")
    public MeterRegistryCustomizer<MeterRegistry> prometheusMetricsCommonTags() {
        return registry -> registry.config().commonTags(
            "application", "smart-campus"
        );
    }

    /**
     * JVM内存指标
     * 
     * @param registry MeterRegistry
     * @return JvmMemoryMetrics
     */
    @Bean
    public JvmMemoryMetrics jvmMemoryMetrics(MeterRegistry registry) {
        JvmMemoryMetrics metrics = new JvmMemoryMetrics();
        metrics.bindTo(registry);
        log.info("JVM内存指标已注册");
        return metrics;
    }

    /**
     * JVM GC指标
     * 
     * @param registry MeterRegistry
     * @return JvmGcMetrics
     */
    @Bean
    public JvmGcMetrics jvmGcMetrics(MeterRegistry registry) {
        JvmGcMetrics metrics = new JvmGcMetrics();
        metrics.bindTo(registry);
        log.info("JVM GC指标已注册");
        return metrics;
    }

    /**
     * JVM线程指标
     * 
     * @param registry MeterRegistry
     * @return JvmThreadMetrics
     */
    @Bean
    public JvmThreadMetrics jvmThreadMetrics(MeterRegistry registry) {
        JvmThreadMetrics metrics = new JvmThreadMetrics();
        metrics.bindTo(registry);
        log.info("JVM线程指标已注册");
        return metrics;
    }

    /**
     * JVM类加载指标
     * 
     * @param registry MeterRegistry
     * @return ClassLoaderMetrics
     */
    @Bean
    public ClassLoaderMetrics classLoaderMetrics(MeterRegistry registry) {
        ClassLoaderMetrics metrics = new ClassLoaderMetrics();
        metrics.bindTo(registry);
        log.info("JVM类加载指标已注册");
        return metrics;
    }

    /**
     * 处理器指标
     * 
     * @param registry MeterRegistry
     * @return ProcessorMetrics
     */
    @Bean
    public ProcessorMetrics processorMetrics(MeterRegistry registry) {
        ProcessorMetrics metrics = new ProcessorMetrics();
        metrics.bindTo(registry);
        log.info("处理器指标已注册");
        return metrics;
    }

    /**
     * 运行时间指标
     * 
     * @param registry MeterRegistry
     * @return UptimeMetrics
     */
    @Bean
    public UptimeMetrics uptimeMetrics(MeterRegistry registry) {
        UptimeMetrics metrics = new UptimeMetrics();
        metrics.bindTo(registry);
        log.info("运行时间指标已注册");
        return metrics;
    }
}
