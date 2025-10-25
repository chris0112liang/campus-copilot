package com.smartcampus.common.core.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步任务配置
 * 
 * 用于日志记录等非关键路径异步化，提升主流程性能
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * 日志记录专用线程池
     * 
     * 特点：
     * - 核心线程2个（低频保存）
     * - 最大线程10个（峰值时）
     * - 队列1000（缓冲突发）
     * - 拒绝策略：CallerRunsPolicy（降级同步保存）
     */
    @Bean("loggingExecutor")
    public Executor loggingExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("logging-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        
        log.info("初始化日志记录线程池: core=2, max=10, queue=1000");
        return executor;
    }

    /**
     * 性能监控专用线程池
     * 
     * 特点：
     * - 核心线程1个（监控非核心）
     * - 最大线程5个
     * - 队列500
     * - 拒绝策略：DiscardOldestPolicy（丢弃最旧任务）
     */
    @Bean("monitoringExecutor")
    public Executor monitoringExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("monitor-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(false); // 监控数据可丢弃
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        
        log.info("初始化性能监控线程池: core=1, max=5, queue=500");
        return executor;
    }

    /**
     * 应用程序任务执行器
     *
     * Flowable 工作流引擎等组件需要此 Bean
     * 返回 AsyncTaskExecutor 类型以兼容 Spring Boot 3.3.5
     *
     * 特点：
     * - 核心线程5个
     * - 最大线程10个
     * - 队列25
     * - 优雅关闭等待60秒
     */
    @Bean(name = "applicationTaskExecutor")
    public AsyncTaskExecutor applicationTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("async-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();

        log.info("初始化应用程序任务执行器: core=5, max=10, queue=25");
        return executor;
    }

    /**
     * 默认异步执行器
     */
    @Override
    public Executor getAsyncExecutor() {
        return loggingExecutor();
    }

    /**
     * 异步异常处理器
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> {
            log.error("异步任务执行失败: method={}, params={}", method.getName(), params, ex);
        };
    }
}
