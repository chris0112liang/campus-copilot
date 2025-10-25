package com.smartcampus.common.infrastructure.outbox;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 对账结果
 */
@Data
@AllArgsConstructor
public class ReconciliationResult {
    private String task;
    private boolean success;
    private String message;
}
