package com.smartcampus.app.job;

import com.smartcampus.common.infrastructure.outbox.OutboxProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

/**
 * Outbox补偿任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRetryJob extends QuartzJobBean {

    private final OutboxProcessor outboxProcessor;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        log.debug("执行Outbox补偿任务");
        outboxProcessor.retryFailed();
    }
}

