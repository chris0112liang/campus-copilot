package com.smartcampus.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * RabbitMQ作业批改消息体
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 用于RabbitMQ传递作业批改任务的消息体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeworkMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 作业内容
     */
    private String content;

    /**
     * AI模型
     */
    private String model;
}
