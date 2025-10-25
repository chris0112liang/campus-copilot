package com.smartcampus.notice.integration.impl;

import com.smartcampus.notice.integration.PushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * 推送服务Mock实现（开发测试环境使用）
 * 
 * 仅用于开发和测试环境，生产环境禁止使用！
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "notice.push.mock-mode", havingValue = "true", matchIfMissing = true)
public class PushServiceMock implements PushService {

    @Override
    public boolean sendPush(Long userId, String title, String content) {
        log.info("【Mock推送】发送单个推送: userId={}, title={}, content={}", 
                userId, title, content);
        return true;  // Mock总是返回成功
    }

    @Override
    public int sendBatchPush(Long[] userIds, String title, String content) {
        log.info("【Mock推送】批量发送推送: count={}, title={}", userIds.length, title);
        return userIds.length;  // Mock返回全部成功
    }

    @Override
    public boolean sendPushWithExtras(Long userId, String title, String content, String extras) {
        log.info("【Mock推送】发送推送（带附加数据）: userId={}, title={}, extras={}", 
                userId, title, extras);
        return true;
    }

    @Override
    public boolean sendPushToTag(String tag, String title, String content) {
        log.info("【Mock推送】发送推送到标签: tag={}, title={}", tag, title);
        return true;
    }

    @Override
    public boolean sendBroadcast(String title, String content) {
        log.info("【Mock推送】发送全员推送: title={}", title);
        return true;
    }
}
