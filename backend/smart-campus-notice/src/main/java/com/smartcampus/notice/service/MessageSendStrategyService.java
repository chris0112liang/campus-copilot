package com.smartcampus.notice.service;

import com.smartcampus.notice.enums.MessagePriority;

/**
 * 消息发送策略服务接口
 * <p>提供消息去重、限流、优先级队列功能</p>
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface MessageSendStrategyService {

    /**
     * 检查消息是否重复
     * <p>防止短时间内向同一用户发送重复消息</p>
     *
     * @param userId         用户ID
     * @param messageContent 消息内容
     * @param messageType    消息类型
     * @return true-通过检查（非重复）；false-重复消息
     */
    boolean checkDuplication(Long userId, String messageContent, String messageType);

    /**
     * 检查是否超过发送频率限制
     * <p>限制用户在单位时间内可接收的消息数量</p>
     *
     * @param userId 用户ID
     * @return true-未超过限制；false-超过限制
     */
    boolean checkRateLimit(Long userId);

    /**
     * 添加消息到优先级队列
     * <p>高优先级消息会被优先处理</p>
     *
     * @param userId          用户ID
     * @param messageContent  消息内容
     * @param priority        消息优先级
     */
    void addToQueue(Long userId, String messageContent, MessagePriority priority);

    /**
     * 从优先级队列中取出一条消息
     * <p>按优先级从高到低，相同优先级按FIFO顺序</p>
     *
     * @return 消息内容，如果队列为空返回null
     */
    String pollFromQueue();

    /**
     * 获取队列中的消息数量
     *
     * @return 消息数量
     */
    int getQueueSize();

    /**
     * 清空优先级队列
     */
    void clearQueue();
}
