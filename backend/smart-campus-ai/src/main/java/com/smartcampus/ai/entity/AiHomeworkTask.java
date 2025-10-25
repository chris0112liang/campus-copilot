package com.smartcampus.ai.entity;

import com.smartcampus.common.model.entity.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * AI作业批改任务实体类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 存储作业批改任务，支持RabbitMQ异步处理和失败重试
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("ai_homework_task")
public class AiHomeworkTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 作业内容
     */
    private String homeworkContent;

    /**
     * AI模型（默认gpt-4）
     */
    private String model;

    /**
     * 状态（pending-待处理，processing-处理中，completed-已完成，failed-失败）
     */
    private String status;

    /**
     * 批改结果
     */
    private String result;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 创建时间
     */    /**
     * 更新时间
     */    /**
     * 逻辑删除（0-未删除，1-已删除）
     */}
