package com.smartcampus.notice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息响应VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "消息响应对象")
public class MessageVO {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "关联通知ID")
    private Long noticeId;

    @Schema(description = "接收人用户ID")
    private Long receiverId;

    @Schema(description = "接收人姓名")
    private String receiverName;

    @Schema(description = "消息标题")
    private String title;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "消息类型描述")
    private String messageTypeDesc;

    @Schema(description = "阅读状态")
    private String readStatus;

    @Schema(description = "阅读状态描述")
    private String readStatusDesc;

    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "推送状态")
    private String pushStatus;

    @Schema(description = "推送渠道")
    private String pushChannel;

    @Schema(description = "推送时间")
    private LocalDateTime pushTime;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;
}
