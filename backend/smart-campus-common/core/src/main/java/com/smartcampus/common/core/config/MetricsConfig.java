package com.smartcampus.common.core.config;

import com.smartcampus.common.persistence.service.OnlineUserService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Micrometer指标配置类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 配置自定义业务指标
 */
@Configuration
@RequiredArgsConstructor
public class MetricsConfig {

    private final OnlineUserService onlineUserService;

    /**
     * 自定义MeterRegistry配置
     */
    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config()
                .commonTags("application", "smart-campus")
                .commonTags("environment", "production");
    }

    /**
     * 选课总数计数器
     */
    @Bean
    public Counter courseSelectionCounter(MeterRegistry registry) {
        return Counter.builder("business.course.selection.total")
                .description("课程选课总数")
                .tag("type", "course")
                .register(registry);
    }

    /**
     * 考试人数计数器
     */
    @Bean
    public Counter examParticipantCounter(MeterRegistry registry) {
        return Counter.builder("business.exam.participant.total")
                .description("考试参加人数")
                .tag("type", "exam")
                .register(registry);
    }

    /**
     * 登录成功计数器
     */
    @Bean
    public Counter loginSuccessCounter(MeterRegistry registry) {
        return Counter.builder("business.login.success.total")
                .description("登录成功总数")
                .tag("type", "auth")
                .register(registry);
    }

    /**
     * 登录失败计数器
     */
    @Bean
    public Counter loginFailureCounter(MeterRegistry registry) {
        return Counter.builder("business.login.failure.total")
                .description("登录失败总数")
                .tag("type", "auth")
                .register(registry);
    }

    /**
     * 在线用户数量仪表
     */
    @Bean
    public Gauge onlineUsersGauge(MeterRegistry registry) {
        return Gauge.builder("business.online.users", this, value -> getOnlineUserCount())
                .description("当前在线用户数")
                .tag("type", "system")
                .register(registry);
    }

    /**
     * API调用耗时计时器
     */
    @Bean
    public Timer apiCallTimer(MeterRegistry registry) {
        return Timer.builder("business.api.call.duration")
                .description("API调用耗时")
                .tag("type", "performance")
                .register(registry);
    }

    /**
     * 获取在线用户数（从Redis获取）
     *
     * <p>通过OnlineUserService查询Redis中的在线用户数量，用于Prometheus监控指标</p>
     *
     * @return 在线用户数
     */
    private double getOnlineUserCount() {
        try {
            return (double) onlineUserService.getOnlineUserCount();
        } catch (Exception e) {
            // 出现异常时返回0，避免影响监控系统
            return 0.0;
        }
    }
}
