package com.smartcampus.ai.service.impl;

import com.smartcampus.ai.adapter.AiAdapter;
import com.smartcampus.ai.adapter.AiAdapterFactory;
import com.smartcampus.ai.dto.AiModelUsage;
import com.smartcampus.ai.dto.ChatMessage;
import com.smartcampus.ai.dto.HomeworkGradingRequest;
import com.smartcampus.ai.dto.HomeworkGradingResponse;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.entity.AiModel;
import com.smartcampus.ai.service.AiModelService;
import com.smartcampus.ai.service.AiProviderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI模型服务实现类 - 重构版使用适配器模式
 *
 * <p>BaSui我重构这个SB代码，原来的代码简直像坨屎！switch-case满天飞，重复代码比天还高！
 * 现在使用适配器模式，优雅地支持多种AI服务商，可扩展性贼他妈的好！
 *
 * <p>支持的功能：
 * <ul>
 *   <li>统一AI服务调用接口（通过适配器模式）</li>
 *   <li>自动降级策略（主模型失败→备用模型）</li>
 *   <li>使用统计和性能监控</li>
 *   <li>流式传输支持</li>
 *   <li>2025年最新AI模型支持</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AiModelServiceImpl implements AiModelService {

    private final AiAdapterFactory adapterFactory;
    private final AiProviderService providerService;

    // 模型使用统计缓存
    private final Map<String, AiModelUsage> usageCache = new ConcurrentHashMap<>();

    @Override
    public String chat(List<ChatMessage> messages, String model) {
        log.info("调用AI模型进行对话: model={}, messageCount={}", model, messages.size());
        long startTime = System.currentTimeMillis();

        try {
            return chatWithoutFallback(messages, model, startTime);
        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            updateModelUsage(model, 0, false, responseTime);

            log.error("AI模型调用失败: model={}, responseTime={}ms", model, responseTime, e);

            // 尝试降级策略
            return tryFallbackModel(messages, model, e);
        }
    }


    /**
     * 核心chat逻辑，不触发降级策略（避免无限递归）
     * BaSui我提取这个方法就是为了防止tryFallbackModel()和chat()互相调用导致死循环！
     * 这个SB bug差点让所有测试都超时挂掉！
     *
     * @param messages 消息列表
     * @param model 模型名称
     * @param startTime 开始时间戳
     * @return AI响应内容
     */
    private String chatWithoutFallback(List<ChatMessage> messages, String model, long startTime) throws Exception {
        // 解析模型信息，获取对应的服务商和适配器
        AiModel aiModel = resolveModel(model);
        if (aiModel == null) {
            log.warn("未找到AI模型: {}", model);
            return handleModelNotFound(model);
        }

        AiProvider provider = providerService.getProviderById(aiModel.getProviderId());
        if (provider == null || !provider.isAvailable()) {
            log.warn("AI服务商不可用: providerId={}", aiModel.getProviderId());
            return handleProviderUnavailable(model, provider != null ? provider.getProviderCode() : "unknown");
        }

        // 获取对应的适配器
        AiAdapter adapter = adapterFactory.getAdapter(provider.getProviderCode());
        if (adapter == null) {
            log.error("未找到适配器: providerCode={}", provider.getProviderCode());
            return "不支持的AI服务商: " + provider.getProviderName();
        }

        // 调用AI服务
        log.info("使用适配器调用AI服务: provider={}, model={}", provider.getProviderCode(), model);
        Map<String, Object> options = buildChatOptions();
        String response = adapter.chat(messages, provider, model, options);

        // 更新使用统计
        long responseTime = System.currentTimeMillis() - startTime;
        updateModelUsage(model, response.length(), true, responseTime);

        log.info("AI调用成功: model={}, responseTime={}ms", model, responseTime);
        return response;
    }

        @Override
    public HomeworkGradingResponse gradeHomework(HomeworkGradingRequest request, String model) {
        long startTime = System.currentTimeMillis();

        try {
            log.info("调用AI模型进行作业批改: model={}, homeworkLength={}",
                model, request.getHomeworkContent().length());

            // 构建作业批改提示词
            String prompt = buildHomeworkGradingPrompt(request);
            List<ChatMessage> messages = Arrays.asList(
                new ChatMessage("system", "你是一个专业的作业批改助手，请根据学生作业和参考答案进行批改。"),
                new ChatMessage("user", prompt)
            );

            // 调用AI进行批改
            String response = chat(messages, model);
            HomeworkGradingResponse result = parseGradingResponse(response);

            // 设置处理时间
            result.setProcessingTime(System.currentTimeMillis() - startTime);

            log.info("作业批改完成: model={}, score={}, processingTime={}ms",
                model, result.getScore(), result.getProcessingTime());

            return result;

        } catch (Exception e) {
            long processingTime = System.currentTimeMillis() - startTime;
            log.error("作业批改失败: model={}, processingTime={}ms", model, processingTime, e);

            return HomeworkGradingResponse.builder()
                .score(0.0)
                .feedback("批改失败：" + e.getMessage() + "，请稍后再试。")
                .gradingResult("系统错误")
                .tokenUsage(0)
                .processingTime(processingTime)
                .build();
        }
    }

    @Override
    public boolean isModelAvailable(String model) {
        try {
            AiModel aiModel = resolveModel(model);
            if (aiModel == null) {
                return false;
            }

            AiProvider provider = providerService.getProviderById(aiModel.getProviderId());
            return provider != null && provider.isAvailable();

        } catch (Exception e) {
            log.error("检查模型可用性失败: model={}", model, e);
            return false;
        }
    }

    @Override
    public List<String> getSupportedModels() {
        try {
            // 获取所有可用的模型列表
            List<AiModel> models = providerService.getAvailableModels();
            return models.stream()
                .map(AiModel::getModelId)
                .sorted()
                .toList();

        } catch (Exception e) {
            log.error("获取支持的模型列表失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public AiModelUsage getModelUsage(String model) {
        return usageCache.computeIfAbsent(model, k -> AiModelUsage.builder()
            .model(model)
            .totalRequests(0L)
            .totalTokens(0L)
            .successRequests(0L)
            .failedRequests(0L)
            .avgResponseTime(0.0)
            .build());
    }

    /**
     * 更新模型使用统计
     */
    private void updateModelUsage(String model, int tokenCount, boolean success, long responseTime) {
        AiModelUsage usage = getModelUsage(model);
        usage.setTotalRequests(usage.getTotalRequests() + 1);
        usage.setTotalTokens(usage.getTotalTokens() + tokenCount);
        
        if (success) {
            usage.setSuccessRequests(usage.getSuccessRequests() + 1);
        } else {
            usage.setFailedRequests(usage.getFailedRequests() + 1);
        }
        
        // 更新平均响应时间
        long totalRequests = usage.getTotalRequests();
        double currentAvg = usage.getAvgResponseTime();
        double newAvg = (currentAvg * (totalRequests - 1) + responseTime) / totalRequests;
        usage.setAvgResponseTime(newAvg);
    }

      // ==================== 适配器模式辅助方法 ====================

    /**
     * 解析模型信息
     * BaSui我设计这个方法，通过模型名称找到对应的模型和服务商信息
     */
    private AiModel resolveModel(String model) {
        try {
            // 先尝试直接从数据库查找
            return providerService.getModelByModelId(model);
        } catch (Exception e) {
            log.warn("从数据库解析模型失败: model={}, 尝试兼容模式", model, e);
            return resolveModelLegacy(model);
        }
    }

    /**
     * 兼容模式解析模型（支持旧的模型名称）
     * BaSui我知道有些老代码还在用旧的模型名称，得兼容一下
     */
    private AiModel resolveModelLegacy(String model) {
        // 这里可以添加旧模型名称到新模型名称的映射
        Map<String, String> modelMapping = new HashMap<>();
        modelMapping.put("gpt-4", "gpt-5"); // 旧GPT-4映射到新的GPT-5
        modelMapping.put("gpt-3.5-turbo", "gpt-4o-mini");
        modelMapping.put("deepseek-chat", "deepseek-chat");
        modelMapping.put("gemini-pro", "gemini-2.5-flash");
        modelMapping.put("z-ai", "z-ai-chat");

        String newModelId = modelMapping.get(model.toLowerCase());
        if (newModelId != null) {
            return providerService.getModelByModelId(newModelId);
        }

        return null;
    }

    /**
     * 处理模型未找到的情况
     */
    private String handleModelNotFound(String model) {
        List<String> availableModels = getSupportedModels();
        if (availableModels.isEmpty()) {
            return "AI服务不可用：请配置至少一个AI服务商。";
        }
        return String.format("指定的AI模型 %s 不可用，请使用以下模型之一：%s",
            model, String.join(", ", availableModels));
    }

    /**
     * 处理服务商不可用的情况
     */
    private String handleProviderUnavailable(String model, String providerCode) {
        List<String> availableModels = getSupportedModels();
        if (availableModels.isEmpty()) {
            return "AI服务商不可用：请检查服务商配置。";
        }
        return String.format("AI服务商 %s 不可用，请尝试其他模型：%s",
            providerCode, String.join(", ", availableModels));
    }

    /**
     * 尝试降级模型
     * BaSui我设计的降级策略：主模型失败→同类型备用模型→其他可用模型
     *
     * 【重要修复】：这个方法现在调用chatWithoutFallback()而不是chat()，
     * 避免了无限递归的SB bug！以前这个bug让所有测试都超时挂掉！
     */
    private String tryFallbackModel(List<ChatMessage> messages, String model, Exception originalError) {
        log.warn("主模型调用失败，尝试降级策略: model={}, error={}", model, originalError.getMessage());

        // 定义降级顺序
        List<String> fallbackOrder = getFallbackModelOrder(model);

        for (String fallbackModel : fallbackOrder) {
            try {
                log.info("尝试降级模型: {} -> {}", model, fallbackModel);
                long startTime = System.currentTimeMillis();
                return chatWithoutFallback(messages, fallbackModel, startTime);
            } catch (Exception e) {
                log.warn("降级模型也失败: {} -> {}, error: {}", model, fallbackModel, e.getMessage());
                continue;
            }
        }

        log.error("所有降级模型都失败了，主模型: {}", model);
        return "AI服务连接失败：所有可用的AI服务都无法连接，请检查网络连接和API密钥配置。";
    }

    /**
     * 获取降级模型顺序
     */
    private List<String> getFallbackModelOrder(String model) {
        List<String> fallbacks = new ArrayList<>();

        // 根据主模型类型确定降级顺序
        if (model.startsWith("gpt-")) {
            fallbacks.add("gpt-4o-mini"); // OpenAI备用
            fallbacks.add("gemini-2.5-flash"); // Google备用
            fallbacks.add("claude-3-5-haiku-20250215"); // Anthropic备用
        } else if (model.startsWith("gemini-")) {
            fallbacks.add("gemini-2.5-flash"); // Google备用
            fallbacks.add("gpt-4o-mini"); // OpenAI备用
            fallbacks.add("claude-3-5-haiku-20250215"); // Anthropic备用
        } else if (model.startsWith("claude-")) {
            fallbacks.add("claude-3-5-haiku-20250215"); // Anthropic备用
            fallbacks.add("gemini-2.5-flash"); // Google备用
            fallbacks.add("gpt-4o-mini"); // OpenAI备用
        } else if (model.startsWith("glm-")) {
            fallbacks.add("glm-3-turbo"); // 智谱备用
            fallbacks.add("gemini-2.5-flash"); // Google备用
        }

        // 添加通用备用模型
        fallbacks.add("deepseek-chat");
        fallbacks.add("z-ai-chat");

        return fallbacks;
    }

    /**
     * 构建聊天选项参数
     */
    private Map<String, Object> buildChatOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("temperature", 0.7);
        options.put("max_tokens", 1000);
        options.put("top_p", 1.0);
        return options;
    }

    /**
     * 构建作业批改提示词
     */
    private String buildHomeworkGradingPrompt(HomeworkGradingRequest request) {
        return String.format("""
            请对以下作业进行批改：

            学生作业：
            %s

            参考答案：
            %s

            请提供以下格式的批改结果：
            1. 总体评分（0-100分）
            2. 具体反馈意见
            3. 改进建议

            请确保评价客观、公正，给出建设性的反馈。
            """, request.getHomeworkContent(), request.getAnswerKey());
    }

    /**
     * 解析批改响应
     */
    protected HomeworkGradingResponse parseGradingResponse(String response) {
        try {
            // 使用正则表达式提取评分（艹，别忘了支持小数分数！）
            Pattern scorePattern = Pattern.compile("(\\d+(?:\\.\\d+)?)[分]|[评分：：]?(\\d+(?:\\.\\d+)?)|(score[：：]?\\s*(\\d+(?:\\.\\d+)?))");
            Matcher matcher = scorePattern.matcher(response);
            
            Double score = 75.0; // 默认分数
            if (matcher.find()) {
                for (int i = 1; i <= matcher.groupCount(); i++) {
                    String group = matcher.group(i);
                    if (group != null) {
                        try {
                            score = Double.parseDouble(group);
                            // 确保分数在0-100范围内
                            score = Math.max(0, Math.min(100, score));
                            break;
                        } catch (NumberFormatException e) {
                            // 忽略解析错误，使用默认值
                        }
                    }
                }
            }

            // 提取反馈内容
            String feedback = extractFeedback(response);
            
            return HomeworkGradingResponse.builder()
                .score(score)
                .feedback(feedback)
                .gradingResult(response)
                .tokenUsage(response.length()) // 简单估算token使用量
                .processingTime(System.currentTimeMillis())
                .build();
        } catch (Exception e) {
            log.error("解析批改响应失败", e);
            return HomeworkGradingResponse.builder()
                .score(75.0)
                .feedback("批改完成，但解析响应时出现问题。")
                .gradingResult(response)
                .tokenUsage(response.length())
                .processingTime(System.currentTimeMillis())
                .build();
        }
    }

    /**
     * 提取反馈内容
     */
    private String extractFeedback(String response) {
        // 尝试提取反馈部分
        String[] feedbackKeywords = {"反馈", "建议", "评价", "意见", "feedback", "suggestion"};
        
        for (String keyword : feedbackKeywords) {
            int index = response.toLowerCase().indexOf(keyword.toLowerCase());
            if (index != -1) {
                // 提取关键词后的内容，最多200字符
                int start = index;
                int end = Math.min(start + 200, response.length());
                String feedback = response.substring(start, end);
                // 去除可能的数字评分
                feedback = feedback.replaceAll("\\d+[分分]?|[0-9]+分", "").trim();
                if (feedback.length() > 10) {
                    return feedback;
                }
            }
        }
        
        // 如果没有找到明确的反馈关键词，返回部分内容作为反馈
        if (response.length() > 100) {
            return response.substring(0, 100) + "...";
        }
        return response;
    }

    @Override
    public String chatWithModel(String modelName, String requestJson) {
        log.info("调用AI模型底层接口: model={}", modelName);
        long startTime = System.currentTimeMillis();

        try {
            // 解析模型信息
            AiModel aiModel = resolveModel(modelName);
            if (aiModel == null) {
                log.warn("未找到AI模型: {}", modelName);
                throw new RuntimeException("未找到AI模型: " + modelName);
            }

            AiProvider provider = providerService.getProviderById(aiModel.getProviderId());
            if (provider == null || !provider.isAvailable()) {
                log.warn("AI服务商不可用: providerId={}", aiModel.getProviderId());
                throw new RuntimeException("AI服务商不可用");
            }

            // 获取适配器
            AiAdapter adapter = adapterFactory.getAdapter(provider.getProviderCode());
            if (adapter == null) {
                log.error("未找到适配器: providerCode={}", provider.getProviderCode());
                throw new RuntimeException("不支持的AI服务商: " + provider.getProviderName());
            }

            // 调用适配器的底层方法
            // 调用适配器的底层方法
            String response = adapter.chatWithRawRequest(requestJson, provider, modelName);
            return response;

        } catch (Exception e) {
            long responseTime = System.currentTimeMillis() - startTime;
            log.error("AI模型底层调用失败: model={}, responseTime={}ms", modelName, responseTime, e);
            throw new RuntimeException("AI模型底层调用失败: " + e.getMessage(), e);
        }
    }
}