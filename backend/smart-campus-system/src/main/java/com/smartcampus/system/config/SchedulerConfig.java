package com.smartcampus.system.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 启用Spring定时任务，管理权限委派状态自动流转
 *
 * 功能说明：
 * 1. 启用@Scheduled注解支持
 * 2. 管理DelegationStatusScheduler定时任务
 * 3. 自动流转权限委派状态（PENDING→ACTIVE→EXPIRED）
 *
 * 定时任务列表：
 * - DelegationStatusScheduler.activatePendingDelegations(): 每5分钟激活待生效的委派
 * - DelegationStatusScheduler.expireActiveDelegations(): 每5分钟过期已到期的委派
 * - DelegationStatusScheduler.cleanupExpiredDelegations(): 每天凌晨2点清理过期记录
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {

    /**
     * 定时任务配置说明：
     *
     * 默认使用Spring的单线程调度器，适用于轻量级定时任务。
     * 如果需要自定义线程池，可以配置TaskScheduler Bean：
     *
     * @Bean
     * public TaskScheduler taskScheduler() {
     *     ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
     *     scheduler.setPoolSize(5);
     *     scheduler.setThreadNamePrefix("scheduler-");
     *     scheduler.initialize();
     *     return scheduler;
     * }
     */
}
