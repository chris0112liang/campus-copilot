package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.notice.enums.NoticeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * 消息订阅配置实体
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("message_subscription")
public class MessageSubscription extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 通知类型
     */
    private NoticeType noticeType;
    
    /**
     * 邮件通知开关
     */
    private Boolean emailEnabled;
    
    /**
     * 短信通知开关
     */
    private Boolean smsEnabled;
    
    /**
     * 推送通知开关
     */
    private Boolean pushEnabled;
    
    /**
     * 站内信开关
     */
    private Boolean siteMessageEnabled;
    
    /**
     * 全局免打扰开关
     */
    private Boolean doNotDisturb;
    
    /**
     * 免打扰开始时间(如22:00)
     */
    private LocalTime disturbStartTime;
    
    /**
     * 免打扰结束时间(如08:00)
     */
    private LocalTime disturbEndTime;
    
}
