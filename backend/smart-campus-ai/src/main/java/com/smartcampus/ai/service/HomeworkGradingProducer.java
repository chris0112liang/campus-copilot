package com.smartcampus.ai.service;

import com.smartcampus.ai.config.RabbitMQConfig;
import com.smartcampus.ai.dto.HomeworkMessage;
import com.smartcampus.ai.entity.AiHomeworkTask;
import com.smartcampus.ai.mapper.AiHomeworkTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 作业批改消息生产者
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 负责将作业批改任务发送到RabbitMQ队列
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class HomeworkGradingProducer {

    private final RabbitTemplate rabbitTemplate;
    private final AiHomeworkTaskMapper taskMapper;

    /**
     * 提交作业批改任务
     *
     * @param userId         用户ID
     * @param homeworkContent 作业内容
     * @param model          AI模型
     * @return 任务ID
     */
    public Long submitHomework(Long userId, String homeworkContent, String model) {
        // 1. 保存任务到数据库（BaSui说：createTime/updateTime/deleted由MyBatis-Plus自动填充，不要手动设置！）
        AiHomeworkTask task = AiHomeworkTask.builder()
            .userId(userId)
            .homeworkContent(homeworkContent)
            .model(model)
            .status("pending")
            .retryCount(0)
            .build();
        
        taskMapper.insert(task);
        
        // 2. 构建消息
        HomeworkMessage message = HomeworkMessage.builder()
            .taskId(task.getId())
            .userId(userId)
            .content(homeworkContent)
            .model(model)
            .build();
        
        // 3. 发送消息到队列
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.HOMEWORK_EXCHANGE,
            RabbitMQConfig.HOMEWORK_ROUTING_KEY,
            message
        );
        
        log.info("作业批改任务已提交: userId={}, taskId={}, model={}", userId, task.getId(), model);
        return task.getId();
    }

    /**
     * 重试失败的任务
     *
     * @param taskId 任务ID
     */
    public void retryTask(Long taskId) {
        AiHomeworkTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }
        
        if (!"failed".equals(task.getStatus())) {
            throw new RuntimeException("只能重试失败的任务");
        }
        
        // 增加重试次数
        task.setRetryCount(task.getRetryCount() + 1);
        task.setStatus("pending");
        task.setUpdateTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        // 构建消息
        HomeworkMessage message = HomeworkMessage.builder()
            .taskId(task.getId())
            .userId(task.getUserId())
            .content(task.getHomeworkContent())
            .model(task.getModel())
            .build();
        
        // 重新发送到队列
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.HOMEWORK_EXCHANGE,
            RabbitMQConfig.HOMEWORK_ROUTING_KEY,
            message
        );
        
        log.info("作业批改任务已重新提交: taskId={}, retryCount={}", taskId, task.getRetryCount());
    }
}