package com.smartcampus.common.infrastructure.outbox;

/**
 * 对账任务
 */
public interface ReconciliationTask {

    String name();

    ReconciliationResult execute();
}
