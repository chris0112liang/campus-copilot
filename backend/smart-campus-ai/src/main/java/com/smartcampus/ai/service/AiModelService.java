package com.smartcampus.ai.service;

import com.smartcampus.ai.dto.AiModelUsage;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.dto.HomeworkGradingRequest;
import com.smartcampus.ai.dto.HomeworkGradingResponse;

import java.util.List;

/**
 * AI模型服务接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 定义AI模型调用的标准接口，支持多种AI服务
 */
public interface AiModelService {

    /**
     * 智能对话
     *
     * @param messages 对话历史消息
     * @param model AI模型名称
     * @return AI回复
     */
    String chat(List<ChatMessage> messages, String model);

    /**
     * 作业批改
     *
     * @param request 批改请求
     * @param model AI模型名称
     * @return 批改结果
     */
    HomeworkGradingResponse gradeHomework(HomeworkGradingRequest request, String model);

    /**
     * 检查模型是否可用
     *
     * @param model 模型名称
     * @return 是否可用
     */
    boolean isModelAvailable(String model);

    /**
     * 获取支持的模型列表
     *
     * @return 模型列表
     */
    List<String> getSupportedModels();

    /**
     * 获取模型使用统计
     *
     * @param model 模型名称
     * @return 使用统计
     */
    AiModelUsage getModelUsage(String model);

    /**
     * 底层AI模型调用（支持Function Calling）
     *
     * <p>这个方法直接发送JSON请求到AI API，用于Agent功能中的Function Calling
     * BaSui说：这是给agent用的底层方法，一般业务别用这个！
     *
     * @param modelName 模型名称
     * @param requestJson 请求JSON字符串（包含messages、tools等参数）
     * @return 响应JSON字符串
     */
    String chatWithModel(String modelName, String requestJson);
}