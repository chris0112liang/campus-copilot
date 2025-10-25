package com.smartcampus.notice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.notice.dto.MessageSubscriptionDTO;
import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;

import java.util.List;

/**
 * 消息订阅服务接口
 *
 * @author BaSui
 * @date 2025-10-16
 */
public interface MessageSubscriptionService extends IService<MessageSubscription> {
    
    /**
     * 初始化用户默认订阅配置
     */
    void initDefaultSubscription(Long userId);
    
    /**
     * 更新用户订阅配置
     */
    void updateSubscription(MessageSubscriptionDTO dto);
    
    /**
     * 查询用户所有订阅配置
     */
    List<MessageSubscription> getUserSubscriptions(Long userId);
    
    /**
     * 查询用户特定类型的订阅配置
     */
    MessageSubscription getUserSubscription(Long userId, NoticeType noticeType);
    
    /**
     * 检查是否允许发送（考虑免打扰时段）
     */
    boolean isAllowedToSend(Long userId, NoticeType noticeType, String channel);
    
    /**
     * 批量更新订阅配置
     */
    void batchUpdateSubscriptions(Long userId, List<MessageSubscriptionDTO> dtos);
}
