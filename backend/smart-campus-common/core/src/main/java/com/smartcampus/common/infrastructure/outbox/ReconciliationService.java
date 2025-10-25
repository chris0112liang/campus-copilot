package com.smartcampus.common.infrastructure.outbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 对账服务
 */
@Slf4j
@Service
public class ReconciliationService {

    private final List<ReconciliationTask> tasks;

    public ReconciliationService(List<ReconciliationTask> tasks) {
        this.tasks = new ArrayList<>(tasks);
    }

    public List<ReconciliationResult> execute() {
        List<ReconciliationResult> results = new ArrayList<>();
        for (ReconciliationTask task : tasks) {
            try {
                ReconciliationResult result = task.execute();
                results.add(result);
            } catch (Exception ex) {
                log.error("对账任务执行失败: {}", task.name(), ex);
                results.add(new ReconciliationResult(task.name(), false, ex.getMessage()));
            }
        }
        return results;
    }
}
