package com.smartcampus.common.persistence.service;

/**
 * 消息发送服务接口
 * <p>用于解耦模块间的消息发送依赖，遵循依赖倒置原则（DIP）</p>
 * <p>各业务模块（如edu）依赖此接口发送消息，notice模块实现此接口</p>
 *
 * @author BaSui
 * @date 2025-10-10
 */
public interface MessageSendService {

    /**
     * 发送系统消息给指定用户
     *
     * @param userId      接收用户ID
     * @param title       消息标题
     * @param content     消息内容
     * @param messageType 消息类型（如：SYSTEM_NOTICE、WARNING、REMINDER）
     * @return 消息ID（发送成功时返回，失败返回null）
     */
    Long sendMessage(Long userId, String title, String content, String messageType);

    /**
     * 批量发送系统消息
     *
     * @param userIds     接收用户ID列表
     * @param title       消息标题
     * @param content     消息内容
     * @param messageType 消息类型
     * @return 成功发送的消息数量
     */
    int batchSendMessage(Long[] userIds, String title, String content, String messageType);

    /**
     * 发送预警消息（edu模块专用）
     * <p>包含预警相关的扩展字段</p>
     *
     * @param userId        接收用户ID
     * @param title         消息标题
     * @param content       消息内容
     * @param warningLevel  预警等级（1-黄色、2-橙色、3-红色）
     * @param warningType   预警类型（1-学分、2-GPA、3-挂科）
     * @return 消息ID
     */
    Long sendWarningMessage(Long userId, String title, String content, Integer warningLevel, Integer warningType);
}
