package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.smartcampus.notice.enums.PushPlatform;
import com.smartcampus.notice.enums.PushStatus;
import com.smartcampus.notice.enums.PushTargetType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * App推送消息记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("push_message")
public class PushMessage {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 消息标题
     */
    private String title;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 目标用户ID列表（JSON数组格式）
     */
    private String userIds;

    /**
     * 目标类型
     */
    private PushTargetType targetType;

    /**
     * 推送平台
     */
    private PushPlatform platform;

    /**
     * 实际推送时间
     */
    private LocalDateTime pushTime;

    /**
     * 推送状态
     */
    private PushStatus status;

    /**
     * 成功数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failedCount;

    /**
     * 扩展数据（JSON格式）
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private String extras;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
