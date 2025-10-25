package com.smartcampus.notice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.notice.dto.MessageSubscriptionDTO;
import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.mapper.MessageSubscriptionMapper;
import com.smartcampus.notice.service.MessageSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 消息订阅服务实现类
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSubscriptionServiceImpl extends ServiceImpl<MessageSubscriptionMapper, MessageSubscription>
        implements MessageSubscriptionService {
    
    private final MessageSubscriptionMapper subscriptionMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDefaultSubscription(Long userId) {
        log.info("初始化用户订阅配置, userId={}", userId);
        
        // 检查是否已初始化
        long count = subscriptionMapper.selectCount(new LambdaQueryWrapper<MessageSubscription>()
                .eq(MessageSubscription::getUserId, userId));
        
        if (count > 0) {
            log.warn("用户订阅配置已存在, userId={}", userId);
            return;
        }
        
        // 创建默认配置
        List<MessageSubscription> subscriptions = new ArrayList<>();
        
        for (NoticeType type : NoticeType.values()) {
            MessageSubscription subscription = new MessageSubscription();
            subscription.setUserId(userId);
            subscription.setNoticeType(type);
            
            // 设置默认值
            subscription.setEmailEnabled(true);
            subscription.setSiteMessageEnabled(true);
            subscription.setPushEnabled(true);
            subscription.setSmsEnabled(false); // 短信默认关闭（费用考虑）
            subscription.setDoNotDisturb(false);
            
            // 考试和财务类通知默认开启短信
            if (type == NoticeType.EXAM || type == NoticeType.FINANCE) {
                subscription.setSmsEnabled(true);
            }
            
            subscriptions.add(subscription);
        }
        
        // 批量插入
        for (MessageSubscription subscription : subscriptions) {
            subscriptionMapper.insert(subscription);
        }
        log.info("用户订阅配置初始化完成, userId={}, count={}", userId, subscriptions.size());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSubscription(MessageSubscriptionDTO dto) {
        log.info("更新用户订阅配置, userId={}, noticeType={}", dto.getUserId(), dto.getNoticeType());
        
        // 查询现有配置
        MessageSubscription existing = subscriptionMapper.selectOne(new LambdaQueryWrapper<MessageSubscription>()
                .eq(MessageSubscription::getUserId, dto.getUserId())
                .eq(MessageSubscription::getNoticeType, dto.getNoticeType()));
        
        if (existing == null) {
            // 不存在则创建新配置
            existing = new MessageSubscription();
            BeanUtils.copyProperties(dto, existing);
            subscriptionMapper.insert(existing);
        } else {
            // 更新现有配置
            if (dto.getEmailEnabled() != null) {
                existing.setEmailEnabled(dto.getEmailEnabled());
            }
            if (dto.getSmsEnabled() != null) {
                existing.setSmsEnabled(dto.getSmsEnabled());
            }
            if (dto.getPushEnabled() != null) {
                existing.setPushEnabled(dto.getPushEnabled());
            }
            if (dto.getSiteMessageEnabled() != null) {
                existing.setSiteMessageEnabled(dto.getSiteMessageEnabled());
            }
            if (dto.getDoNotDisturb() != null) {
                existing.setDoNotDisturb(dto.getDoNotDisturb());
            }
            if (dto.getDisturbStartTime() != null) {
                existing.setDisturbStartTime(dto.getDisturbStartTime());
            }
            if (dto.getDisturbEndTime() != null) {
                existing.setDisturbEndTime(dto.getDisturbEndTime());
            }
            
            subscriptionMapper.updateById(existing);
        }
        
        log.info("用户订阅配置更新成功, id={}", existing.getId());
    }
    
    @Override
    public List<MessageSubscription> getUserSubscriptions(Long userId) {
        return subscriptionMapper.selectList(new LambdaQueryWrapper<MessageSubscription>()
                .eq(MessageSubscription::getUserId, userId)
                .orderByAsc(MessageSubscription::getNoticeType));
    }
    
    @Override
    public MessageSubscription getUserSubscription(Long userId, NoticeType noticeType) {
        MessageSubscription subscription = subscriptionMapper.selectOne(new LambdaQueryWrapper<MessageSubscription>()
                .eq(MessageSubscription::getUserId, userId)
                .eq(MessageSubscription::getNoticeType, noticeType));
        
        if (subscription == null) {
            log.warn("用户订阅配置不存在, userId={}, noticeType={}", userId, noticeType);
            // 自动初始化
            initDefaultSubscription(userId);
            subscription = subscriptionMapper.selectOne(new LambdaQueryWrapper<MessageSubscription>()
                    .eq(MessageSubscription::getUserId, userId)
                    .eq(MessageSubscription::getNoticeType, noticeType));
        }
        
        return subscription;
    }
    
    @Override
    public boolean isAllowedToSend(Long userId, NoticeType noticeType, String channel) {
        MessageSubscription subscription = getUserSubscription(userId, noticeType);
        
        if (subscription == null) {
            return false;
        }
        
        // 检查全局免打扰
        if (Boolean.TRUE.equals(subscription.getDoNotDisturb())) {
            log.debug("用户已开启全局免打扰, userId={}, noticeType={}", userId, noticeType);
            return false;
        }
        
        // 检查免打扰时段
        if (isInDoNotDisturbTime(subscription)) {
            log.debug("当前时间在免打扰时段内, userId={}, noticeType={}", userId, noticeType);
            return false;
        }
        
        // 检查渠道开关
        return switch (channel.toLowerCase()) {
            case "email" -> Boolean.TRUE.equals(subscription.getEmailEnabled());
            case "sms" -> Boolean.TRUE.equals(subscription.getSmsEnabled());
            case "push" -> Boolean.TRUE.equals(subscription.getPushEnabled());
            case "site" -> Boolean.TRUE.equals(subscription.getSiteMessageEnabled());
            default -> {
                log.warn("未知的通知渠道: {}", channel);
                yield false;
            }
        };
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateSubscriptions(Long userId, List<MessageSubscriptionDTO> dtos) {
        log.info("批量更新用户订阅配置, userId={}, count={}", userId, dtos.size());
        
        for (MessageSubscriptionDTO dto : dtos) {
            dto.setUserId(userId);
            updateSubscription(dto);
        }
        
        log.info("批量更新用户订阅配置完成, userId={}", userId);
    }
    
    /**
     * 检查是否在免打扰时段内
     */
    private boolean isInDoNotDisturbTime(MessageSubscription subscription) {
        LocalTime startTime = subscription.getDisturbStartTime();
        LocalTime endTime = subscription.getDisturbEndTime();
        
        if (startTime == null || endTime == null) {
            return false;
        }
        
        LocalTime now = LocalTime.now();
        
        // 处理跨天情况（如22:00-08:00）
        if (startTime.isAfter(endTime)) {
            return now.isAfter(startTime) || now.isBefore(endTime);
        } else {
            return now.isAfter(startTime) && now.isBefore(endTime);
        }
    }
}
