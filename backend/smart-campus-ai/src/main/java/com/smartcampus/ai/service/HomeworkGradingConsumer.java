package com.smartcampus.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartcampus.ai.config.RabbitMQConfig;
import com.smartcampus.ai.dto.HomeworkGradingRequest;
import com.smartcampus.ai.dto.HomeworkGradingResponse;
import com.smartcampus.ai.dto.HomeworkMessage;
import com.smartcampus.ai.entity.AiHomeworkTask;
import com.smartcampus.ai.mapper.AiHomeworkTaskMapper;
import com.smartcampus.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.rabbitmq.client.Channel;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 作业批改消息消费者
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 处理RabbitMQ中的作业批改任务，集成真实AI API进行作业批改
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HomeworkGradingConsumer {

    private final AiHomeworkTaskMapper taskMapper;
    private final AiModelService aiModelService;
    private final ObjectMapper objectMapper;
    
    /**
     * 默认AI模型
     */
    private String defaultModel = "gpt-4";

    /**
     * 处理作业批改任务
     *
     * @param homeworkMessage 消息内容
     * @param channel         RabbitMQ通道
     * @param deliveryTag     投递标签
     */
    @RabbitListener(queues = RabbitMQConfig.HOMEWORK_QUEUE)
    public void processHomeworkGrading(
        @Payload HomeworkMessage homeworkMessage,
        Channel channel,
        @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag
    ) {
        log.info("接收到作业批改任务: {}", homeworkMessage.getTaskId());
        
        try {
            // 1. 查询任务
            AiHomeworkTask task = taskMapper.selectById(homeworkMessage.getTaskId());
            if (task == null) {
                log.error("任务不存在: {}", homeworkMessage.getTaskId());
                channel.basicAck(deliveryTag, false);
                return;
            }
            
            // 2. 更新任务状态为处理中
            task.setStatus("processing");
            task.setUpdateTime(LocalDateTime.now());
            taskMapper.updateById(task);
            
            // 3. 调用AI进行批改
            HomeworkGradingResponse response = gradeHomeworkWithAI(task, homeworkMessage);
            
            // 4. 更新任务结果
            updateTaskWithResult(task, response);
            
            // 5. 确认消息处理完成
            channel.basicAck(deliveryTag, false);
            log.info("作业批改任务处理完成: {}", homeworkMessage.getTaskId());
            
        } catch (Exception e) {
            log.error("作业批改任务处理失败: {}", homeworkMessage.getTaskId(), e);
            try {
                // 处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("消息确认失败", ioException);
            }
        }
    }

    /**
     * 调用AI进行作业批改
     *
     * @param task    作业任务
     * @param message 消息内容
     * @return 批改结果
     */
    private HomeworkGradingResponse gradeHomeworkWithAI(AiHomeworkTask task, HomeworkMessage message) {
        String model = StringUtils.hasText(message.getModel()) ? message.getModel() : defaultModel;
        
        // 检查模型可用性
        if (!aiModelService.isModelAvailable(model)) {
            log.warn("首选模型不可用: {}, 尝试使用默认模型: {}", model, defaultModel);
            if (!aiModelService.isModelAvailable(defaultModel)) {
                throw new BusinessException("AI服务不可用，请稍后再试");
            }
            model = defaultModel;
        }
        
        // 构建批改请求
        HomeworkGradingRequest request = new HomeworkGradingRequest();
        request.setHomeworkContent(message.getContent());
        request.setHomeworkType("general"); // 默认类型
        request.setSubject("general");      // 默认学科
        request.setAnswerKey("");           // 暂时为空，后续可扩展
        
        try {
            // 调用AI服务进行批改
            HomeworkGradingResponse response = aiModelService.gradeHomework(request, model);
            
            log.info("作业批改成功, 任务ID: {}, 模型: {}, 得分: {}", 
                task.getId(), model, response.getScore());
            
            return response;
        } catch (Exception e) {
            log.error("作业批改失败, 任务ID: {}, 模型: {}", task.getId(), model, e);
            
            // 如果不是默认模型，尝试使用默认模型重试
            if (!model.equals(defaultModel) && aiModelService.isModelAvailable(defaultModel)) {
                log.info("尝试使用默认模型重试: {}", defaultModel);
                return aiModelService.gradeHomework(request, defaultModel);
            }
            
            throw new BusinessException("作业批改失败: " + e.getMessage());
        }
    }

    /**
     * 更新任务结果
     *
     * @param task     作业任务
     * @param response 批改结果
     */
    private void updateTaskWithResult(AiHomeworkTask task, HomeworkGradingResponse response) {
        task.setStatus("completed");
        task.setUpdateTime(LocalDateTime.now());
        
        // 构建详细结果JSON
        Map<String, Object> detailResult = new HashMap<>();
        detailResult.put("score", response.getScore());
        detailResult.put("feedback", response.getFeedback());
        detailResult.put("gradingResult", response.getGradingResult());
        detailResult.put("tokenUsage", response.getTokenUsage());
        detailResult.put("processingTime", response.getProcessingTime());
        
        try {
            String resultJson = objectMapper.writeValueAsString(detailResult);
            task.setResult(resultJson);
        } catch (Exception e) {
            log.error("序列化批改结果失败", e);
            task.setResult(response.getFeedback());
        }
        
        taskMapper.updateById(task);
    }
}