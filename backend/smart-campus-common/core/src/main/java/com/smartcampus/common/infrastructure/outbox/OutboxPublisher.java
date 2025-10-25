package com.smartcampus.common.infrastructure.outbox;

import com.alibaba.fastjson2.JSON;
import com.smartcampus.common.core.config.OutboxProperties;
import com.smartcampus.common.model.entity.base.OutboxEvent;
import com.smartcampus.common.model.enums.OutboxStatus;
import com.smartcampus.common.persistence.service.OutboxEventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Outbox事件发布
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventService outboxEventService;
    private final OutboxProperties outboxProperties;

    @Transactional(rollbackFor = Exception.class)
    public Long publish(String aggregateType, String aggregateId, String eventType, Object payload) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(aggregateType);
        event.setAggregateId(aggregateId);
        event.setEventType(eventType);
        event.setPayload(JSON.toJSONString(payload));
        event.setStatus(OutboxStatus.PENDING.name());
        event.setRetryCount(0);
        event.setMaxRetry(outboxProperties.getMaxRetry());
        event.setNextRetryAt(LocalDateTime.now());
        event.setTraceId(MDC.get("traceId"));
        outboxEventService.createEvent(event);
        log.debug("记录Outbox事件: {}-{}", aggregateType, eventType);
        return event.getId();
    }
}
