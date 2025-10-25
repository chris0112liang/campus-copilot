package com.smartcampus.common.infrastructure.outbox.tasks;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.model.entity.base.OutboxEvent;
import com.smartcampus.common.model.enums.OutboxStatus;
import com.smartcampus.common.persistence.mapper.OutboxEventMapper;
import com.smartcampus.common.infrastructure.outbox.ReconciliationResult;
import com.smartcampus.common.infrastructure.outbox.ReconciliationTask;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Outbox健康对账
 */
@Component
@RequiredArgsConstructor
public class OutboxHealthReconciliationTask implements ReconciliationTask {

    private final OutboxEventMapper outboxEventMapper;

    @Override
    public String name() {
        return "outbox-health";
    }

    @Override
    public ReconciliationResult execute() {
        long pending = outboxEventMapper.selectCount(new LambdaQueryWrapper<OutboxEvent>()
            .eq(OutboxEvent::getStatus, OutboxStatus.PENDING.name()));
        long failed = outboxEventMapper.selectCount(new LambdaQueryWrapper<OutboxEvent>()
            .eq(OutboxEvent::getStatus, OutboxStatus.FAILED.name()));
        boolean healthy = failed == 0;
        String message = String.format("pending=%d, failed=%d", pending, failed);
        return new ReconciliationResult(name(), healthy, message);
    }
}
