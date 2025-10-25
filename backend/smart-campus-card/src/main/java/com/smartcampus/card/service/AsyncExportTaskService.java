package com.smartcampus.card.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 异步导出任务服务 - A3任务
 *
 * @author BaSui
 * @date 2025-10-15
 * @description 管理异步导出任务，支持任务提交、状态查询、取消、超时控制
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncExportTaskService {

    private final RedissonClient redissonClient;

    /**
     * Redis中任务状态的key前缀
     */
    private static final String TASK_KEY_PREFIX = "export:task:";

    /**
     * 正在运行的任务（内存存储，用于取消）
     */
    private final ConcurrentHashMap<String, CompletableFuture<Void>> runningTasks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ExportTaskStatus> taskStore = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, LocalDateTime> timeoutStore = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ExportTaskRequest> requestStore = new ConcurrentHashMap<>();

    /**
     * 提交导出任务
     *
     * @param request 任务请求
     * @return 任务ID
     */
    public String submitExportTask(ExportTaskRequest request) {
        String taskId = "EXPORT_" + UUID.randomUUID().toString().replace("-", "");

        ExportTaskStatus status = ExportTaskStatus.builder()
                .taskId(taskId)
                .status("PENDING")
                .progress(0)
                .createTime(LocalDateTime.now())
                .build();

        requestStore.put(taskId, request);
        taskStore.put(taskId, status);

        if (request != null && request.getTimeoutMinutes() != null && request.getTimeoutMinutes() > 0) {
            timeoutStore.put(taskId, status.getCreateTime().plusMinutes(request.getTimeoutMinutes()));
        }

        CompletableFuture<Void> future = new CompletableFuture<>();
        runningTasks.put(taskId, future);

        saveTaskStatus(taskId, status);
        log.info("提交导出任务成功，taskId: {}", taskId);
        return taskId;
    }
    /**
     * 查询任务状态
     *
     * @param taskId 任务ID
     * @return 任务状态
     */
    public ExportTaskStatus getTaskStatus(String taskId) {
        ExportTaskStatus status = taskStore.get(taskId);
        if (status == null) {
            return ExportTaskStatus.builder()
                    .taskId(taskId)
                    .status("NOT_FOUND")
                    .progress(0)
                    .build();
        }

        if (isPendingStatus(status.getStatus())) {
            handleTimeoutIfNecessary(taskId, status);
        }

        return status;
    }

    /**
     * 取消任务
     *
     * @param taskId 任务ID
     * @return 是否成功取消
     */
    public boolean cancelTask(String taskId) {
        CompletableFuture<Void> future = runningTasks.get(taskId);

        if (future != null && !future.isDone()) {
            boolean cancelled = future.cancel(true);
            if (cancelled) {
                updateStatus(taskId, status -> {
                    status.setStatus("CANCELLED");
                    status.setProgress(0);
                    status.setCompleteTime(LocalDateTime.now());
                });
                runningTasks.remove(taskId);
                log.info("取消任务成功，taskId: {}", taskId);
                return true;
            }
        }

        return false;
    }

    /**
     * 完成任务
     *
     * @param taskId      任务ID
     * @param downloadUrl 下载URL
     */
    public void completeTask(String taskId, String downloadUrl) {
        updateStatus(taskId, status -> {
            status.setStatus("SUCCESS");
            status.setProgress(100);
            status.setDownloadUrl(downloadUrl);
            status.setCompleteTime(LocalDateTime.now());
        });
        runningTasks.remove(taskId);
    }

    /**
     * 任务失败
     *
     * @param taskId       任务ID
     * @param errorMessage 错误信息
     */
    public void failTask(String taskId, String errorMessage) {
        updateStatus(taskId, status -> {
            status.setStatus("FAILED");
            status.setErrorMessage(errorMessage);
            status.setCompleteTime(LocalDateTime.now());
            status.setProgress(100);
        });
        runningTasks.remove(taskId);
    }

    /**
     * 更新任务进度
     *
     * @param taskId   任务ID
     * @param progress 进度（0-100）
     */
    public void updateProgress(String taskId, int progress) {
        updateStatus(taskId, status -> status.setProgress(Math.max(0, Math.min(100, progress))));
    }

    /**
     * 保存任务状态到Redis
     */
    private void saveTaskStatus(String taskId, ExportTaskStatus status) {
        taskStore.put(taskId, status);
        try {
            RMap<String, ExportTaskStatus> taskMap = redissonClient.getMap(TASK_KEY_PREFIX + taskId);
            if (taskMap != null) {
                taskMap.put("status", status);
                taskMap.expire(Duration.ofDays(7));
            }
        } catch (Exception e) {
            log.debug("保存任务状态到Redis失败: {}", e.getMessage());
        }
    }

    /**
     * 清理过期任务
     *
     * @param days 多少天前的任务
     * @return 清理数量
     */
    public int cleanupExpiredTasks(int days) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        List<String> toRemove = taskStore.values().stream()
                .filter(status -> status.getCompleteTime() != null && status.getCompleteTime().isBefore(threshold))
                .map(ExportTaskStatus::getTaskId)
                .toList();

        toRemove.forEach(taskId -> {
            taskStore.remove(taskId);
            timeoutStore.remove(taskId);
            requestStore.remove(taskId);
            runningTasks.remove(taskId);
        });

        log.info("清理{}天前的过期任务，共清理{}个", days, toRemove.size());
        return toRemove.size();
    }

    /**
     * 查询任务列表
     *
     * @param page     页码
     * @param pageSize 每页大小
     * @return 任务列表
     */
    public TaskListResult queryTasks(int page, int pageSize) {
        int validPage = Math.max(page, 1);
        int validSize = Math.max(pageSize, 1);

        List<ExportTaskStatus> all = new ArrayList<>(taskStore.values());
        all.sort(Comparator.comparing(ExportTaskStatus::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())));

        int fromIndex = Math.min((validPage - 1) * validSize, all.size());
        int toIndex = Math.min(fromIndex + validSize, all.size());

        List<ExportTaskStatus> items = all.subList(fromIndex, toIndex).stream()
                .map(this::cloneStatus)
                .toList();

        return TaskListResult.builder()
                .items(items)
                .total((long) all.size())
                .page(validPage)
                .pageSize(validSize)
                .build();
    }

    private ExportTaskStatus cloneStatus(ExportTaskStatus status) {
        return ExportTaskStatus.builder()
                .taskId(status.getTaskId())
                .status(status.getStatus())
                .progress(status.getProgress())
                .downloadUrl(status.getDownloadUrl())
                .errorMessage(status.getErrorMessage())
                .createTime(status.getCreateTime())
                .completeTime(status.getCompleteTime())
                .build();
    }

    private boolean isPendingStatus(String status) {
        return Objects.equals(status, "PENDING") || Objects.equals(status, "RUNNING");
    }

    private void handleTimeoutIfNecessary(String taskId, ExportTaskStatus status) {
        LocalDateTime deadline = timeoutStore.get(taskId);
        if (deadline != null && LocalDateTime.now().isAfter(deadline)) {
            status.setStatus("TIMEOUT");
            status.setProgress(100);
            status.setCompleteTime(LocalDateTime.now());
            saveTaskStatus(taskId, status);
            runningTasks.remove(taskId);
            log.warn("任务超时: {}", taskId);
        }
    }

    private void updateStatus(String taskId, java.util.function.Consumer<ExportTaskStatus> updater) {
        taskStore.compute(taskId, (id, current) -> {
            ExportTaskStatus status = current;
            if (status == null) {
                status = ExportTaskStatus.builder()
                        .taskId(taskId)
                        .status("PENDING")
                        .progress(0)
                        .createTime(LocalDateTime.now())
                        .build();
            }
            ExportTaskStatus mutable = cloneStatus(status);
            updater.accept(mutable);
            saveTaskStatus(taskId, mutable);
            if (!isPendingStatus(mutable.getStatus())) {
                timeoutStore.remove(taskId);
            }
            return mutable;
        });
    }
}
