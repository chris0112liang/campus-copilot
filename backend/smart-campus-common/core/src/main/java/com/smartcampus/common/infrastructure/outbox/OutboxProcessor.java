package com.smartcampus.common.infrastructure.outbox;

import com.smartcampus.common.core.config.OutboxProperties;
import com.smartcampus.common.model.entity.base.OutboxEvent;
import com.smartcampus.common.persistence.service.OutboxEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Outbox事件处理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final OutboxEventService outboxEventService;
    private final OutboxEventDispatcher dispatcher;
    private final OutboxProperties outboxProperties;

    @Transactional(rollbackFor = Exception.class)
    public void relay() {
        List<OutboxEvent> events = outboxEventService.fetchPending(outboxProperties.getRelayBatchSize());
        if (events.isEmpty()) {
            return;
        }
        for (OutboxEvent event : events) {
            try {
                boolean success = dispatcher.dispatch(event);
                if (success) {
                    outboxEventService.markSuccess(event);
                } else {
                    outboxEventService.markFailed(event, outboxProperties.getMaxRetry(), outboxProperties.getRetryBackoffSeconds());
                }
            } catch (Exception ex) {
                log.error("Outbox事件分发失败，id={}", event.getId(), ex);
                outboxEventService.markFailed(event, outboxProperties.getMaxRetry(), outboxProperties.getRetryBackoffSeconds());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void retryFailed() {
        List<OutboxEvent> events = outboxEventService.fetchRetryable(outboxProperties.getRetryBatchSize());
        for (OutboxEvent event : events) {
            try {
                boolean success = dispatcher.dispatch(event);
                if (success) {
                    outboxEventService.markSuccess(event);
                } else {
                    outboxEventService.markFailed(event, outboxProperties.getMaxRetry(), outboxProperties.getRetryBackoffSeconds());
                }
            } catch (Exception ex) {
                log.error("Outbox失败补偿再次失败，id={}", event.getId(), ex);
                outboxEventService.markFailed(event, outboxProperties.getMaxRetry(), outboxProperties.getRetryBackoffSeconds());
            }
        }
    }
}
