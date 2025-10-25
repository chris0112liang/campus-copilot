package com.smartcampus.card.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 卡务模块异步配置
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 配置异步执行器，用于实时检测等异步任务
 */
@Slf4j
@Configuration
@EnableAsync
public class CardAsyncConfig implements AsyncConfigurer {

    /**
     * 异常检测专用线程池
     *
     * @return 线程池执行器
     */
    @Bean(name = "anomalyDetectionExecutor")
    public Executor anomalyDetectionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数（根据CPU核心数设置）
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
        
        // 最大线程数（核心数的2倍）
        executor.setMaxPoolSize(Runtime.getRuntime().availableProcessors() * 2);
        
        // 队列容量（处理背压）
        executor.setQueueCapacity(10000);
        
        // 线程名称前缀
        executor.setThreadNamePrefix("anomaly-detect-");
        
        // 线程存活时间（秒）
        executor.setKeepAliveSeconds(60);
        
        // 拒绝策略：调用者运行（避免任务丢失）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务完成后关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        
        log.info("初始化异常检测线程池：核心线程数={}，最大线程数={}，队列容量={}", 
                executor.getCorePoolSize(), 
                executor.getMaxPoolSize(), 
                executor.getQueueCapacity());
        
        return executor;
    }

    /**
     * 默认异步执行器（用于其他异步任务）
     *
     * @return 线程池执行器
     */
    @Override
    @Bean(name = "taskExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("async-task-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        return executor;
    }
}
