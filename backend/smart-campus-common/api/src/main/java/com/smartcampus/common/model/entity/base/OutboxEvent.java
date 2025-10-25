package com.smartcampus.common.model.entity.base;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Outbox事件
 */
@Data
@TableName("outbox_event")
public class OutboxEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String aggregateType;

    private String aggregateId;

    private String eventType;

    private String payload;

    private String status;

    private Integer retryCount;

    private Integer maxRetry;

    private LocalDateTime nextRetryAt;

    @TableField("create_time")
    private LocalDateTime createdAt;

    @TableField("update_time")
    private LocalDateTime updatedAt;

    private String traceId;
}
