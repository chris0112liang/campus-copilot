package com.smartcampus.common.persistence.service.alert;

/**
 * 告警渠道接口
 * 
 * 统一抽象不同告警渠道（钉钉、企业微信、邮件等）的发送行为
 * 
 * @author BaSui
 * @date 2025-10-19
 */
public interface AlertChannel {

    /**
     * 发送告警消息
     * 
     * @param message 告警消息
     */
    void send(AlertMessage message);

    /**
     * 获取渠道类型
     * 
     * @return 渠道类型（dingtalk/wechat/email/sms等）
     */
    String getChannelType();

    /**
     * 检查渠道是否可用
     * 
     * @return true-可用，false-不可用
     */
    boolean isEnabled();
}
