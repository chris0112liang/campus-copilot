package com.smartcampus.notice.dto;

import com.smartcampus.notice.enums.NoticeType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

/**
 * 消息订阅配置 DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@Schema(description = "消息订阅配置DTO")
public class MessageSubscriptionDTO {
    
    @Schema(description = "用户ID")
    private Long userId;
    
    @Schema(description = "通知类型")
    private NoticeType noticeType;
    
    @Schema(description = "邮件通知开关")
    private Boolean emailEnabled;
    
    @Schema(description = "短信通知开关")
    private Boolean smsEnabled;
    
    @Schema(description = "推送通知开关")
    private Boolean pushEnabled;
    
    @Schema(description = "站内信开关")
    private Boolean siteMessageEnabled;
    
    @Schema(description = "全局免打扰开关")
    private Boolean doNotDisturb;
    
    @Schema(description = "免打扰开始时间(如22:00)")
    private LocalTime disturbStartTime;
    
    @Schema(description = "免打扰结束时间(如08:00)")
    private LocalTime disturbEndTime;
}
