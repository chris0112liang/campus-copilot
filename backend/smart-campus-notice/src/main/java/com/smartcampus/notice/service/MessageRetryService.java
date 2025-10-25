package com.smartcampus.notice.service;

import com.smartcampus.notice.dto.RetryableMessage;

/**
 * 消息重试服务接口
 * <p>处理推送失败的消息重试逻辑</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface MessageRetryService {

    /**
     * 发送消息到重试队列
     *
     * @param message 可重试消息
     */
    void sendToRetryQueue(RetryableMessage message);

    /**
     * 重试发送消息
     *
     * @param message 可重试消息
     * @return true-重试成功；false-重试失败
     */
    boolean retryMessage(RetryableMessage message);

    /**
     * 计算重试延时（毫秒）
     * <p>使用指数退避策略：delay = baseDelay * 2^(retryCount-1)</p>
     *
     * @param retryCount 重试次数
     * @return 延时毫秒数
     */
    long calculateRetryDelay(int retryCount);

    /**
     * 记录消息状态
     *
     * @param message      消息
     * @param success      是否成功
     * @param errorMessage 错误信息（失败时）
     */
    void recordMessageStatus(RetryableMessage message, boolean success, String errorMessage);
}
