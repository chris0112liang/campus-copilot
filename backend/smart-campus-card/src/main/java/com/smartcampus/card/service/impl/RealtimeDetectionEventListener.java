package com.smartcampus.card.service.impl;

import com.smartcampus.card.event.TransactionCreatedEvent;
import com.smartcampus.card.service.AnomalyDetectionService;
import com.smartcampus.card.vo.AnomalyAlertVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 实时检测事件监听器 - B1任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 监听交易创建事件，异步执行实时异常检测
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RealtimeDetectionEventListener {

    private final AnomalyDetectionService anomalyDetectionService;

    /**
     * 处理交易创建事件（异步）
     *
     * @param event 交易创建事件
     */
    @Async("anomalyDetectionExecutor")
    @EventListener
    public void onTransactionCreated(TransactionCreatedEvent event) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 记录事件到达时间
            long eventDelay = startTime - event.getPublishTimestamp();
            if (eventDelay > 100) {
                log.warn("事件延迟较高: {}ms, 交易号: {}", 
                        eventDelay, event.getTransaction().getTransactionNo());
            }

            // 执行实时异常检测
            List<AnomalyAlertVO> alerts = anomalyDetectionService.detectTransaction(
                    event.getTransaction());

            // 处理检测结果
            if (!alerts.isEmpty()) {
                log.warn("检测到 {} 个异常告警，交易号: {}", 
                        alerts.size(), event.getTransaction().getTransactionNo());
                handleAlerts(alerts);
            }

            // 记录处理时间
            long processingTime = System.currentTimeMillis() - startTime;
            if (processingTime > 100) {
                log.warn("检测耗时较长: {}ms, 交易号: {}", 
                        processingTime, event.getTransaction().getTransactionNo());
            }

        } catch (Exception e) {
            log.error("实时检测失败，交易号: {}", 
                    event.getTransaction().getTransactionNo(), e);
            // 这里可以实现重试机制或将失败事件发送到死信队列
            throw new RuntimeException("实时检测失败", e);
        }
    }

    /**
     * 处理告警
     */
    private void handleAlerts(List<AnomalyAlertVO> alerts) {
        for (AnomalyAlertVO alert : alerts) {
            log.info("处理告警: {} - {}", alert.getAnomalyType(), alert.getDescription());
            // 实际应用中应该发送通知、记录日志、触发后续处理流程等
        }
    }
}
