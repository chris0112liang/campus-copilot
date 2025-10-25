package com.smartcampus.common.persistence.service.alert;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 告警服务统一入口
 * 
 * 策略模式：根据渠道类型动态选择告警实现
 * 
 * @author BaSui
 * @date 2025-10-19
 */
@Slf4j
@Service
public class AlertService {

    private final Map<String, AlertChannel> channels;

    /**
     * 构造器注入所有告警渠道
     * 
     * @param channelList Spring自动注入所有AlertChannel实现
     */
    public AlertService(List<AlertChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(
                        AlertChannel::getChannelType,
                        channel -> channel,
                        (old, newChannel) -> newChannel
                ));
        
        log.info("初始化告警服务，已注册渠道: {}", channels.keySet());
    }

    /**
     * 发送告警到指定渠道
     * 
     * @param channelType 渠道类型（dingtalk/wechat/email）
     * @param message 告警消息
     * @return true-发送成功，false-渠道不存在或未启用
     */
    public boolean send(String channelType, AlertMessage message) {
        AlertChannel channel = channels.get(channelType);
        
        if (channel == null) {
            log.warn("告警渠道不存在: {}", channelType);
            return false;
        }
        
        if (!channel.isEnabled()) {
            log.debug("告警渠道未启用: {}", channelType);
            return false;
        }
        
        try {
            channel.send(message);
            log.info("告警发送成功: channel={}, title={}", channelType, message.getTitle());
            return true;
        } catch (Exception e) {
            log.error("告警发送失败: channel={}, title={}", channelType, message.getTitle(), e);
            return false;
        }
    }

    /**
     * 发送告警到指定渠道（简化版）
     * 
     * @param channelType 渠道类型
     * @param title 告警标题
     * @param content 告警内容
     * @return true-发送成功
     */
    public boolean send(String channelType, String title, String content) {
        AlertMessage message = AlertMessage.builder()
                .title(title)
                .content(content)
                .build();
        
        return send(channelType, message);
    }

    /**
     * 广播告警到所有可用渠道
     * 
     * @param message 告警消息
     * @return 成功发送的渠道数量
     */
    public int broadcast(AlertMessage message) {
        int successCount = 0;
        
        for (AlertChannel channel : channels.values()) {
            if (channel.isEnabled()) {
                try {
                    channel.send(message);
                    successCount++;
                    log.info("广播告警成功: channel={}, title={}", 
                            channel.getChannelType(), message.getTitle());
                } catch (Exception e) {
                    log.error("广播告警失败: channel={}, title={}", 
                            channel.getChannelType(), message.getTitle(), e);
                }
            }
        }
        
        log.info("广播告警完成: 成功{}/总计{}", successCount, channels.size());
        return successCount;
    }

    /**
     * 异步广播告警到所有可用渠道
     * 
     * @param message 告警消息
     * @return CompletableFuture<成功数量>
     */
    public CompletableFuture<Integer> broadcastAsync(AlertMessage message) {
        return CompletableFuture.supplyAsync(() -> broadcast(message));
    }

    /**
     * 获取所有可用的告警渠道
     * 
     * @return 渠道类型列表
     */
    public List<String> getAvailableChannels() {
        return channels.values().stream()
                .filter(AlertChannel::isEnabled)
                .map(AlertChannel::getChannelType)
                .collect(Collectors.toList());
    }

    /**
     * 检查指定渠道是否可用
     * 
     * @param channelType 渠道类型
     * @return true-可用
     */
    public boolean isChannelAvailable(String channelType) {
        AlertChannel channel = channels.get(channelType);
        return channel != null && channel.isEnabled();
    }
}
