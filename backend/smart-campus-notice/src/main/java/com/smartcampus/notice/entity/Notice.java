package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.notice.enums.NoticePublishStatus;
import com.smartcampus.notice.enums.NoticeTargetType;
import com.smartcampus.notice.enums.NoticeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 通知公告实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示系统中的通知公告信息，包括通知基本信息、推送配置、发布状态、统计信息等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_notice")
public class Notice extends BaseEntity {

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容（富文本HTML）
     */
    private String content;

    /**
     * 通知类型
     * @see NoticeType
     */
    private String noticeType;

    /**
     * 推送目标类型
     * @see NoticeTargetType
     */
    private String targetType;

    /**
     * 推送目标值（JSON数组，如角色ID、专业ID等）
     */
    private String targetValue;

    /**
     * 推送渠道（逗号分隔）: SITE_MESSAGE(站内信), SMS(短信), EMAIL(邮件), APP_PUSH(APP推送)
     */
    private String pushChannels;

    /**
     * 附件ID列表（逗号分隔，关联file_info表）
     */
    private String attachmentIds;

    /**
     * 发布状态
     * @see NoticePublishStatus
     */
    private String publishStatus;

    /**
     * 发布时间（定时发布时使用）
     */
    private LocalDateTime publishTime;

    /**
     * 发布人ID
     */
    private Long publisherId;

    /**
     * 发布人姓名
     */
    private String publisherName;

    /**
     * 发布部门
     */
    private String publishDept;

    /**
     * 总接收人数
     */
    private Integer totalReceivers;

    /**
     * 已读人数
     */
    private Integer readCount;

    /**
     * 状态（ACTIVE-启用, INACTIVE-停用, DELETED-已删除）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;
}
