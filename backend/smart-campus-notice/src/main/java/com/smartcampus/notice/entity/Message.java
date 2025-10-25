package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.notice.enums.MessageReadStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示每个用户接收到的消息记录，用于消息中心展示
 */
@Data
@TableName("sys_message")
public class Message {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联通知ID
     */
    private Long noticeId;

    /**
     * 接收人用户ID
     */
    private Long receiverId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 消息标题（冗余存储）
     */
    private String title;

    /**
     * 消息内容（冗余存储）
     */
    private String content;

    /**
     * 消息类型
     */
    private String messageType;

    /**
     * 阅读状态
     * @see MessageReadStatus
     */
    private String readStatus;

    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

    /**
     * 推送状态（SUCCESS-成功, FAILED-失败, PENDING-待推送）
     */
    private String pushStatus;

    /**
     * 推送渠道
     */
    private String pushChannel;

    /**
     * 推送时间
     */
    private LocalDateTime pushTime;
    
    /**
     * 是否已撤回
     */
    private Boolean recalled;
    
    /**
     * 撤回时间
     */
    private LocalDateTime recallTime;
    
    /**
     * 撤回原因
     */
    private String recallReason;

    /**
     * 状态（ACTIVE-正常, DELETED-已删除）
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
