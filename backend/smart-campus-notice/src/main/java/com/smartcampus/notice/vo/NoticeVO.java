package com.smartcampus.notice.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知公告响应VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "通知公告响应对象")
public class NoticeVO {

    @Schema(description = "通知ID")
    private Long id;

    @Schema(description = "通知标题")
    private String title;

    @Schema(description = "通知内容（富文本HTML）")
    private String content;

    @Schema(description = "通知类型")
    private String noticeType;

    @Schema(description = "通知类型描述")
    private String noticeTypeDesc;

    @Schema(description = "推送目标类型")
    private String targetType;

    @Schema(description = "推送目标类型描述")
    private String targetTypeDesc;

    @Schema(description = "推送目标值")
    private String targetValue;

    @Schema(description = "推送渠道")
    private String pushChannels;

    @Schema(description = "附件ID列表")
    private String attachmentIds;

    @Schema(description = "发布状态")
    private String publishStatus;

    @Schema(description = "发布状态描述")
    private String publishStatusDesc;

    @Schema(description = "发布时间")
    private LocalDateTime publishTime;

    @Schema(description = "发布人ID")
    private Long publisherId;

    @Schema(description = "发布人姓名")
    private String publisherName;

    @Schema(description = "发布部门")
    private String publishDept;

    @Schema(description = "总接收人数")
    private Integer totalReceivers;

    @Schema(description = "已读人数")
    private Integer readCount;

    @Schema(description = "阅读率（百分比）")
    private Double readRate;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;
}
