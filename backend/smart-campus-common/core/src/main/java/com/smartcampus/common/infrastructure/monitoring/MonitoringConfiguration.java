package com.smartcampus.common.infrastructure.monitoring;

import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationRegistryCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Duration;

/**
 * Micrometer监控配置
 */
@Slf4j
@Configuration
public class MonitoringConfiguration {

    private static final String EXECUTOR_THREAD_NAME_PREFIX = "metrics-sampler-";

    @Bean
    @ConditionalOnMissingBean
    public ObservationRegistryCustomizer<ObservationRegistry> observationRegistryCustomizer() {
        return registry -> registry.observationConfig().observationPredicate((name, context) -> true);
    }

    @Bean
    @ConditionalOnBean(MeterRegistry.class)
    public MeterFilter httpServerHistogramFilter() {
        return new MeterFilter() {
            @Override
            public DistributionStatisticConfig configure(Meter.Id id, DistributionStatisticConfig config) {
                if ("http.server.requests".equals(id.getName())) {
                    DistributionStatisticConfig custom = DistributionStatisticConfig.builder()
                        .percentiles(0.5, 0.75, 0.95, 0.99)
                        .minimumExpectedValue(Duration.ofMillis(5).toNanos() / 1_000_000_000d)
                        .maximumExpectedValue(Duration.ofSeconds(10).toNanos() / 1_000_000_000d)
                        .build();
                    return custom.merge(config);
                }
                return config;
            }
        };
    }

    @Bean
    @ConditionalOnBean(MeterRegistry.class)
    public MeterRegistryCustomizer<MeterRegistry> meterRegistryCustomizer() {
        return registry -> registry.config().commonTags("service", "smart-campus");
    }

    @Bean
    @ConditionalOnMissingBean(name = "observationThreadPool")
    public TaskExecutor observationThreadPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix(EXECUTOR_THREAD_NAME_PREFIX);
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(200);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Bean
    @ConditionalOnMissingBean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}
