package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息阅读记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录消息的详细阅读记录，用于统计分析
 */
@Data
@TableName("sys_message_read")
public class MessageRead {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 通知ID
     */
    private Long noticeId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 阅读时长（秒）
     */
    private Integer readDuration;

    /**
     * 阅读设备（WEB-网页, APP-手机APP, H5-移动网页）
     */
    private String readDevice;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
