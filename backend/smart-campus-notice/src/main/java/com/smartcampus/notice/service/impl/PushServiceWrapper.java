package com.smartcampus.notice.service.impl;

import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.integration.PushService;
import com.smartcampus.notice.service.MessageSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 推送服务包装器（支持订阅过滤）
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 使用构造器注入替代字段注入，提升代码质量（BaSui优化 2025-10-23）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PushServiceWrapper {

    private final MessageSubscriptionService subscriptionService;

    private final PushService pushService;
    
    // ==================== 🔥 支持订阅过滤的方法 ====================
    
    /**
     * 发送APP推送（支持订阅过滤）
     *
     * @param userId 用户ID（用于订阅检查，可为null表示系统推送）
     * @param title 推送标题
     * @param content 推送内容
     * @param noticeType 通知类型（用于订阅检查，可为null表示不检查）
     * @return 是否发送成功
     */
    public boolean sendPush(Long userId, String title, String content, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收推送
        if (!isAllowedToSendPush(userId, noticeType)) {
            log.info("用户已关闭推送订阅，跳过发送，userId={}, noticeType={}", userId, noticeType);
            return false;
        }
        
        // 调用实际的推送服务
        return sendPushInternal(userId, title, content);
    }
    
    /**
     * 批量发送推送（支持订阅过滤）
     *
     * @param userIds 用户ID数组
     * @param title 推送标题
     * @param content 推送内容
     * @param noticeType 通知类型
     * @return 实际发送的推送数量
     */
    public int sendBatchPush(Long[] userIds, String title, String content, NoticeType noticeType) {
        if (userIds == null || userIds.length == 0) {
            log.warn("批量发送推送失败：用户ID列表为空");
            return 0;
        }
        
        int successCount = 0;
        for (Long userId : userIds) {
            // 🔥 逐个检查订阅权限
            if (isAllowedToSendPush(userId, noticeType)) {
                if (sendPushInternal(userId, title, content)) {
                    successCount++;
                }
            } else {
                log.debug("用户已关闭推送订阅，跳过发送，userId={}", userId);
            }
        }
        
        log.info("批量推送发送完成，目标数: {}, 实际发送: {}", userIds.length, successCount);
        return successCount;
    }
    
    /**
     * 检查是否允许发送推送（订阅过滤核心逻辑）
     *
     * @param userId 用户ID
     * @param noticeType 通知类型
     * @return true-允许发送，false-拒绝发送
     */
    private boolean isAllowedToSendPush(Long userId, NoticeType noticeType) {
        // 1. userId为null，表示系统级推送，不检查订阅
        if (userId == null) {
            log.debug("系统级推送，跳过订阅检查");
            return true;
        }
        
        // 2. noticeType为null，无法判断类型，默认允许发送
        if (noticeType == null) {
            log.debug("通知类型为null，跳过订阅检查");
            return true;
        }
        
        // 3. 调用订阅服务检查
        try {
            return subscriptionService.isAllowedToSend(userId, noticeType, "push");
        } catch (Exception e) {
            log.error("订阅检查失败，默认允许发送，userId={}, noticeType={}, error={}", 
                    userId, noticeType, e.getMessage());
            // 发生异常时，默认允许发送（避免阻塞业务）
            return true;
        }
    }
    
    /**
     * 实际发送推送（内部方法）
     * ✅ 调用真实的推送服务
     *
     * @param userId 用户ID
     * @param title 推送标题
     * @param content 推送内容
     * @return 是否发送成功
     */
    private boolean sendPushInternal(Long userId, String title, String content) {
        try {
            // ✅ 调用真实推送服务（配置驱动，自动选择Real或Mock实现）
            return pushService.sendPush(userId, title, content);
            
        } catch (Exception e) {
            log.error("发送APP推送失败，userId={}, title={}", userId, title, e);
            return false;
        }
    }
}
