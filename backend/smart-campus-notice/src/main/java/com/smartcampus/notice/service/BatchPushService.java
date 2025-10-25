package com.smartcampus.notice.service;

import com.smartcampus.notice.dto.BatchPushRequest;
import com.smartcampus.notice.dto.BatchPushResult;

import java.util.concurrent.CompletableFuture;

/**
 * 批量推送服务接口
 * <p>处理大规模用户批量推送</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface BatchPushService {

    /**
     * 同步批量推送
     *
     * @param request 批量推送请求
     * @return 推送结果
     */
    BatchPushResult batchPush(BatchPushRequest request);

    /**
     * 异步批量推送
     *
     * @param request 批量推送请求
     * @return 异步结果Future
     */
    CompletableFuture<BatchPushResult> batchPushAsync(BatchPushRequest request);

    /**
     * 获取批量推送任务状态
     *
     * @param taskId 任务ID
     * @return 推送结果（含进度信息）
     */
    BatchPushResult getBatchPushStatus(String taskId);

    /**
     * 取消批量推送任务
     *
     * @param taskId 任务ID
     * @return true-取消成功；false-取消失败
     */
    boolean cancelBatchPush(String taskId);
}
