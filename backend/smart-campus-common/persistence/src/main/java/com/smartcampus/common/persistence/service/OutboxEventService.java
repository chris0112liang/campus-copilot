package com.smartcampus.common.persistence.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.model.entity.base.OutboxEvent;
import com.smartcampus.common.model.enums.OutboxStatus;
import com.smartcampus.common.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Outbox事件服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxEventService extends ServiceImpl<OutboxEventMapper, OutboxEvent> {

    @Transactional(rollbackFor = Exception.class)
    public OutboxEvent createEvent(OutboxEvent event) {
        event.setStatus(OutboxStatus.PENDING.name());
        event.setRetryCount(0);
        if (event.getMaxRetry() == null || event.getMaxRetry() <= 0) {
            event.setMaxRetry(5);
        }
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());
        save(event);
        return event;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<OutboxEvent> fetchPending(int limit) {
        List<OutboxEvent> candidates = baseMapper.selectList(new LambdaQueryWrapper<OutboxEvent>()
            .eq(OutboxEvent::getStatus, OutboxStatus.PENDING.name())
            .orderByAsc(OutboxEvent::getCreatedAt)
            .last("LIMIT " + limit));
        List<OutboxEvent> locked = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (OutboxEvent event : candidates) {
            int updated = baseMapper.update(null, new LambdaUpdateWrapper<OutboxEvent>()
                .eq(OutboxEvent::getId, event.getId())
                .eq(OutboxEvent::getStatus, OutboxStatus.PENDING.name())
                .set(OutboxEvent::getStatus, OutboxStatus.PROCESSING.name())
                .set(OutboxEvent::getUpdatedAt, now));
            if (updated > 0) {
                event.setStatus(OutboxStatus.PROCESSING.name());
                event.setUpdatedAt(now);
                locked.add(event);
            }
        }
        return locked;
    }

    @Transactional(rollbackFor = Exception.class)
    public List<OutboxEvent> fetchRetryable(int limit) {
        LocalDateTime now = LocalDateTime.now();
        List<OutboxEvent> candidates = baseMapper.selectList(new LambdaQueryWrapper<OutboxEvent>()
            .eq(OutboxEvent::getStatus, OutboxStatus.FAILED.name())
            .le(OutboxEvent::getNextRetryAt, now)
            .apply("retry_count < max_retry")
            .orderByAsc(OutboxEvent::getUpdatedAt)
            .last("LIMIT " + limit));
        List<OutboxEvent> locked = new ArrayList<>();
        for (OutboxEvent event : candidates) {
            int updated = baseMapper.update(null, new LambdaUpdateWrapper<OutboxEvent>()
                .eq(OutboxEvent::getId, event.getId())
                .eq(OutboxEvent::getStatus, OutboxStatus.FAILED.name())
                .set(OutboxEvent::getStatus, OutboxStatus.PROCESSING.name())
                .set(OutboxEvent::getUpdatedAt, now));
            if (updated > 0) {
                event.setStatus(OutboxStatus.PROCESSING.name());
                event.setUpdatedAt(now);
                locked.add(event);
            }
        }
        return locked;
    }

    @Transactional(rollbackFor = Exception.class)
    public void markSuccess(OutboxEvent event) {
        baseMapper.update(null, new LambdaUpdateWrapper<OutboxEvent>()
            .eq(OutboxEvent::getId, event.getId())
            .set(OutboxEvent::getStatus, OutboxStatus.SENT.name())
            .set(OutboxEvent::getUpdatedAt, LocalDateTime.now()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void markFailed(OutboxEvent event, int maxRetry, long retryBackoffSeconds) {
        int retryCount = event.getRetryCount() == null ? 0 : event.getRetryCount();
        retryCount++;
        boolean reachMax = retryCount >= maxRetry;
        LocalDateTime nextRetry = reachMax ? null : LocalDateTime.now().plusSeconds(retryBackoffSeconds * Math.max(1, retryCount));
        baseMapper.update(null, new LambdaUpdateWrapper<OutboxEvent>()
            .eq(OutboxEvent::getId, event.getId())
            .set(OutboxEvent::getStatus, OutboxStatus.FAILED.name())
            .set(OutboxEvent::getRetryCount, retryCount)
            .set(OutboxEvent::getNextRetryAt, nextRetry)
            .set(OutboxEvent::getUpdatedAt, LocalDateTime.now()));
    }
}
