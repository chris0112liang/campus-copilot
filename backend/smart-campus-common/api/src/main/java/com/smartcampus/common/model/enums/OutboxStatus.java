package com.smartcampus.common.model.enums;

/**
 * Outbox事件状态
 */
public enum OutboxStatus {
    PENDING,
    PROCESSING,
    SENT,
    FAILED
}
