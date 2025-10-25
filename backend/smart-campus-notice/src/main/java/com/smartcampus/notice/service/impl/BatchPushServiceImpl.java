package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.dto.BatchPushRequest;
import com.smartcampus.notice.dto.BatchPushResult;
import com.smartcampus.notice.dto.SmsRequest;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.PushChannel;
import com.smartcampus.notice.service.BatchPushService;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.notice.service.MessageSendStrategyService;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.notice.service.SmsService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * 批量推送服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchPushServiceImpl implements BatchPushService {

    private final MessageSendStrategyService strategyService;
    private final MailService mailService;
    private final SmsService smsService;
    private final UserService userService;
    private final MessageService messageService;

    /**
     * 批次大小（每批处理的用户数）
     */
    @Value("${batch.push.batch-size:100}")
    private int batchSize;

    /**
     * 并发线程数
     */
    @Value("${batch.push.concurrency:5}")
    private int concurrency;

    /**
     * 任务状态缓存（实际生产应使用Redis）
     */
    private final Map<String, BatchPushResult> taskStatusMap = new ConcurrentHashMap<>();

    /**
     * 任务取消标记
     */
    private final Map<String, Boolean> taskCancelMap = new ConcurrentHashMap<>();

    /**
     * 线程池
     */
    private final ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Override
    public BatchPushResult batchPush(BatchPushRequest request) {
        // 生成任务ID
        String taskId = request.getTaskId() != null ? request.getTaskId() : generateTaskId();
        request.setTaskId(taskId);

        log.info("开始批量推送，taskId={}, total={}, channel={}",
                taskId, request.getUserIds().size(), request.getChannel());

        // 初始化结果（如果不存在）
        BatchPushResult result = taskStatusMap.get(taskId);
        if (result == null) {
            result = initResult(request);
            taskStatusMap.put(taskId, result);
        }

        try {
            // 分批处理
            List<Long> userIds = request.getUserIds();
            int totalBatches = (int) Math.ceil((double) userIds.size() / batchSize);
            int processedCount = 0;

            for (int i = 0; i < totalBatches; i++) {
                // 检查是否取消
                if (isCancelled(taskId)) {
                    result.setCancelled(true);
                    result.setCompleted(true);
                    log.info("批量推送任务已取消，taskId={}", taskId);
                    break;
                }

                int start = i * batchSize;
                int end = Math.min(start + batchSize, userIds.size());
                List<Long> batchUserIds = userIds.subList(start, end);

                // 处理当前批次
                processBatch(request, batchUserIds, result);

                // 更新进度
                result.setProcessedBatches(i + 1);
                if (request.getTrackProgress() != null && request.getTrackProgress()) {
                    updateProgress(result, userIds.size());
                }

                // 速率控制（在批次处理后应用）
                if (request.getRateLimit() != null && request.getRateLimit() > 0) {
                    processedCount += batchUserIds.size();
                    log.debug("批次{}完成，已处理{}条，总批次{}，rateLimit={}", 
                            i + 1, processedCount, totalBatches, request.getRateLimit());
                    // 如果不是最后一个批次，应用延时
                    if (i < totalBatches - 1) {
                        log.info("应用速率控制，processed={}, rateLimit={}", processedCount, request.getRateLimit());
                        applyRateLimit(request.getRateLimit(), processedCount);
                    }
                }
            }

            // 完成
            result.setCompleted(true);
            result.setEndTime(LocalDateTime.now());
            result.setDurationMillis(
                    java.time.Duration.between(result.getStartTime(), result.getEndTime()).toMillis()
            );

            log.info("批量推送完成，taskId={}, success={}, failed={}",
                    taskId, result.getSuccess(), result.getFailed());

        } catch (Exception e) {
            log.error("批量推送异常，taskId={}", taskId, e);
            result.setCompleted(true);
            result.setErrorMessage(e.getMessage());
        }

        return result;
    }

    @Override
    @Async
    public CompletableFuture<BatchPushResult> batchPushAsync(BatchPushRequest request) {
        // 生成任务ID并立即放入状态缓存
        String taskId = request.getTaskId() != null ? request.getTaskId() : generateTaskId();
        request.setTaskId(taskId);
        
        // 初始化状态
        BatchPushResult initialStatus = initResult(request);
        taskStatusMap.put(taskId, initialStatus);
        
        return CompletableFuture.supplyAsync(() -> batchPush(request), executorService);
    }

    @Override
    public BatchPushResult getBatchPushStatus(String taskId) {
        return taskStatusMap.get(taskId);
    }

    @Override
    public boolean cancelBatchPush(String taskId) {
        if (taskStatusMap.containsKey(taskId)) {
            taskCancelMap.put(taskId, true);
            log.info("取消批量推送任务，taskId={}", taskId);
            return true;
        }
        return false;
    }

    /**
     * 处理单个批次
     */
    private void processBatch(BatchPushRequest request, List<Long> batchUserIds, BatchPushResult result) {
        for (Long userId : batchUserIds) {
            try {
                boolean success = pushToUser(request, userId);
                if (success) {
                    result.setSuccess(result.getSuccess() + 1);
                } else {
                    result.setFailed(result.getFailed() + 1);
                    result.getFailedUserIds().add(userId);
                    
                    // 失败重试
                    if (Boolean.TRUE.equals(request.getRetryOnFailure())) {
                        success = retryPush(request, userId);
                        if (success) {
                            result.setSuccess(result.getSuccess() + 1);
                            result.setFailed(result.getFailed() - 1);
                            result.getFailedUserIds().remove(userId);
                            result.setRetryCount(result.getRetryCount() + 1);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("推送失败，userId={}", userId, e);
                result.setFailed(result.getFailed() + 1);
                result.getFailedUserIds().add(userId);
            }
        }
    }

    /**
     * 推送给单个用户
     */
    private boolean pushToUser(BatchPushRequest request, Long userId) {
        // 去重检查
        if (!strategyService.checkDuplication(userId, request.getContent(), request.getChannel().getCode())) {
            log.debug("消息重复，跳过推送，userId={}", userId);
            return false;
        }

        // 限流检查
        if (!strategyService.checkRateLimit(userId)) {
            log.debug("用户限流，跳过推送，userId={}", userId);
            return false;
        }

        // 获取用户信息
        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("用户不存在，跳过推送，userId={}", userId);
            return false;
        }

        // 根据渠道推送
        try {
            switch (request.getChannel()) {
                case EMAIL:
                    return sendEmail(user, request);
                case SMS:
                    return sendSms(user, request);
                case SITE_MESSAGE:
                    return sendSiteMessage(user, request);
                default:
                    log.warn("不支持的推送渠道: {}", request.getChannel());
                    return false;
            }
        } catch (Exception e) {
            log.error("推送失败，userId={}, channel={}", userId, request.getChannel(), e);
            return false;
        }
    }

    /**
     * 发送邮件
     */
    private boolean sendEmail(User user, BatchPushRequest request) {
        if (!StringUtils.hasText(user.getEmail())) {
            log.warn("用户邮箱为空，无法发送邮件，userId={}", user.getId());
            return false;
        }
        
        try {
            mailService.sendSimpleMail(user.getEmail(), request.getTitle(), request.getContent());
            log.debug("邮件发送成功，userId={}, email={}", user.getId(), user.getEmail());
            return true;
        } catch (Exception e) {
            log.error("邮件发送失败，userId={}, email={}", user.getId(), user.getEmail(), e);
            return false;
        }
    }

    /**
     * 发送短信
     */
    private boolean sendSms(User user, BatchPushRequest request) {
        if (!StringUtils.hasText(user.getPhone())) {
            log.warn("用户手机号为空，无法发送短信，userId={}", user.getId());
            return false;
        }
        
        try {
            SmsRequest smsRequest = new SmsRequest();
            smsRequest.setPhoneNumber(user.getPhone());
            smsRequest.setTemplateCode("SMS_BATCH_PUSH"); // 默认模板
            // 可以从request中获取模板参数
            
            smsService.sendSms(smsRequest);
            log.debug("短信发送成功，userId={}, phone={}", user.getId(), user.getPhone());
            return true;
        } catch (Exception e) {
            log.error("短信发送失败，userId={}, phone={}", user.getId(), user.getPhone(), e);
            return false;
        }
    }

    /**
     * 发送站内信
     */
    private boolean sendSiteMessage(User user, BatchPushRequest request) {
        try {
            Message message = new Message();
            message.setReceiverId(user.getId());
            message.setReceiverName(user.getRealName());
            message.setTitle(request.getTitle());
            message.setContent(request.getContent());
            message.setMessageType("BATCH_PUSH");
            message.setReadStatus("UNREAD");
            message.setPushStatus("SUCCESS");
            message.setPushChannel(PushChannel.SITE_MESSAGE.getCode());
            message.setPushTime(LocalDateTime.now());
            message.setRecalled(false);
            message.setStatus("ACTIVE");
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());
            
            messageService.save(message);
            log.debug("站内信发送成功，userId={}", user.getId());
            return true;
        } catch (Exception e) {
            log.error("站内信发送失败，userId={}", user.getId(), e);
            return false;
        }
    }

    /**
     * 重试推送
     */
    private boolean retryPush(BatchPushRequest request, Long userId) {
        int maxRetries = request.getMaxRetries() != null ? request.getMaxRetries() : 2;
        
        for (int i = 0; i < maxRetries; i++) {
            try {
                Thread.sleep(1000 * (i + 1)); // 延迟递增
                boolean success = pushToUser(request, userId);
                if (success) {
                    log.info("重试推送成功，userId={}, retryCount={}", userId, i + 1);
                    return true;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        log.warn("重试推送失败，userId={}, maxRetries={}", userId, maxRetries);
        return false;
    }

    /**
     * 初始化结果
     */
    private BatchPushResult initResult(BatchPushRequest request) {
        return BatchPushResult.builder()
                .taskId(request.getTaskId())
                .total(request.getUserIds().size())
                .success(0)
                .failed(0)
                .failedUserIds(new ArrayList<>())
                .completed(false)
                .cancelled(false)
                .progressPercentage(0)
                .processedBatches(0)
                .retryCount(0)
                .startTime(LocalDateTime.now())
                .build();
    }

    /**
     * 更新进度
     */
    private void updateProgress(BatchPushResult result, int total) {
        int processed = result.getSuccess() + result.getFailed();
        result.setProgressPercentage((int) ((processed * 100.0) / total));
    }

    /**
     * 应用速率控制
     * <p>根据已处理数量和速率限制计算延时</p>
     * <p>例如：已处理6条，限速2条/秒，需要延时3秒</p>
     */
    private void applyRateLimit(int rateLimit, int processedCount) {
        // 计算应该延时的秒数
        // processed=6, rateLimit=2 => 需要3秒 => 6/2=3
        int delaySeconds = processedCount / rateLimit;
        
        if (delaySeconds > 0) {
            try {
                long delayMillis = delaySeconds * 1000L;
                log.debug("速率控制延时: {}ms (processed={}, rateLimit={})", 
                        delayMillis, processedCount, rateLimit);
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("速率控制延时被中断");
            }
        }
    }

    /**
     * 检查任务是否取消
     */
    private boolean isCancelled(String taskId) {
        return Boolean.TRUE.equals(taskCancelMap.get(taskId));
    }

    /**
     * 生成任务ID
     */
    private String generateTaskId() {
        return "BATCH_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
