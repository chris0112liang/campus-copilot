package com.smartcampus.notice.integration;

/**
 * 推送服务接口
 * 用于对接第三方推送平台（极光推送/个推/阿里云移动推送等）
 *
 * @author BaSui
 * @date 2025-10-23
 */
public interface PushService {
    
    /**
     * 发送单个推送通知
     *
     * @param userId 用户ID（用作推送别名）
     * @param title 推送标题
     * @param content 推送内容
     * @return 是否发送成功
     */
    boolean sendPush(Long userId, String title, String content);
    
    /**
     * 批量发送推送通知
     *
     * @param userIds 用户ID数组
     * @param title 推送标题
     * @param content 推送内容
     * @return 成功发送的数量
     */
    int sendBatchPush(Long[] userIds, String title, String content);
    
    /**
     * 发送推送通知（带额外数据）
     *
     * @param userId 用户ID
     * @param title 推送标题
     * @param content 推送内容
     * @param extras 额外数据（JSON格式）
     * @return 是否发送成功
     */
    boolean sendPushWithExtras(Long userId, String title, String content, String extras);
    
    /**
     * 发送推送到指定标签的用户
     *
     * @param tag 标签（如：学生、教师、管理员）
     * @param title 推送标题
     * @param content 推送内容
     * @return 是否发送成功
     */
    boolean sendPushToTag(String tag, String title, String content);
    
    /**
     * 发送全员推送
     *
     * @param title 推送标题
     * @param content 推送内容
     * @return 是否发送成功
     */
    boolean sendBroadcast(String title, String content);
}
