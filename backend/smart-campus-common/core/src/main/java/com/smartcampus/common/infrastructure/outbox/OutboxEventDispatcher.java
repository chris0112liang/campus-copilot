package com.smartcampus.common.infrastructure.outbox;

import com.smartcampus.common.model.entity.base.OutboxEvent;

/**
 * Outbox事件分发器
 */
public interface OutboxEventDispatcher {

    boolean dispatch(OutboxEvent event);
}
