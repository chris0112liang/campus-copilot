package com.smartcampus.app.job;

import com.smartcampus.common.infrastructure.outbox.ReconciliationResult;
import com.smartcampus.common.infrastructure.outbox.ReconciliationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 对账任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconciliationJob extends QuartzJobBean {

    private final ReconciliationService reconciliationService;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        List<ReconciliationResult> results = reconciliationService.execute();
        results.forEach(result -> {
            if (result.isSuccess()) {
                log.info("对账成功: {} -> {}", result.getTask(), result.getMessage());
            } else {
                log.warn("对账失败: {} -> {}", result.getTask(), result.getMessage());
            }
        });
    }
}

