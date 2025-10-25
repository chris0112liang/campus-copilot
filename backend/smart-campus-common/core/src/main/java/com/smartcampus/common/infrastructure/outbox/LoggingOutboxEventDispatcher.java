package com.smartcampus.common.infrastructure.outbox;

import com.smartcampus.common.model.entity.base.OutboxEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * 默认日志分发器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoggingOutboxEventDispatcher implements OutboxEventDispatcher {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public boolean dispatch(OutboxEvent event) {
        log.info("Outbox事件分发: id={}, type={}, aggregate={}", event.getId(), event.getEventType(), event.getAggregateType());
        eventPublisher.publishEvent(event);
        return true;
    }
}
