package com.smartcampus.ai.adapter;

import com.smartcampus.ai.entity.AiProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI适配器工厂类
 *
 * <p>BaSui我设计这个工厂类，就是负责根据不同的AI服务商创建对应的适配器实例。
 * 这样系统就可以动态支持不同的AI厂商，牛逼！
 *
 * <p>支持的厂商：
 * <ul>
 *   <li>OpenAI - GPT系列模型</li>
 *   <li>Anthropic - Claude系列模型</li>
 *   <li>Google AI - Gemini系列模型</li>
 *   <li>智谱AI - ChatGLM系列模型</li>
 *   <li>DeepSeek - 深度求索模型</li>
 *   <li>z.ai - z.ai模型</li>
 * </ul>
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@Component
public class AiAdapterFactory {

    private final Map<String, AiAdapter> adapterMap = new HashMap<>();

    /**
     * 构造函数 - 自动注入所有适配器实例（Spring自动调用，无需@Autowired）
     */
    public AiAdapterFactory(List<AiAdapter> adapters) {
        for (AiAdapter adapter : adapters) {
            for (String providerCode : adapter.getSupportedProviderCodes()) {
                AiAdapter existing = adapterMap.put(providerCode, adapter);
                if (existing != null) {
                    log.warn("检测到重复的适配器配置: providerCode={}, existing={}, new={}",
                        providerCode, existing.getAdapterName(), adapter.getAdapterName());
                }
                log.info("注册AI适配器: providerCode={}, adapter={}",
                    providerCode, adapter.getAdapterName());
            }
        }
        log.info("AI适配器工厂初始化完成，共支持 {} 个厂商", adapterMap.size());
    }

    /**
     * 根据服务商编码获取适配器
     *
     * @param providerCode 服务商编码
     * @return 对应的适配器实例
     * @throws IllegalArgumentException 如果找不到对应的适配器
     */
    public AiAdapter getAdapter(String providerCode) {
        AiAdapter adapter = adapterMap.get(providerCode.toLowerCase());
        if (adapter == null) {
            throw new IllegalArgumentException("不支持的AI服务商: " + providerCode +
                "，支持的服务商: " + getSupportedProviders());
        }
        return adapter;
    }

    /**
     * 根据Provider实体获取适配器
     *
     * @param provider AI服务商配置
     * @return 对应的适配器实例
     * @throws IllegalArgumentException 如果找不到对应的适配器
     */
    public AiAdapter getAdapter(AiProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("Provider不能为空");
        }
        return getAdapter(provider.getProviderCode());
    }

    /**
     * 检查是否支持指定的服务商
     *
     * @param providerCode 服务商编码
     * @return 是否支持
     */
    public boolean isSupported(String providerCode) {
        return adapterMap.containsKey(providerCode.toLowerCase());
    }

    /**
     * 获取所有支持的服务商编码
     *
     * @return 服务商编码列表
     */
    public List<String> getSupportedProviders() {
        return adapterMap.keySet().stream().sorted().toList();
    }

    /**
     * 获取所有适配器信息
     *
     * @return 适配器信息映射
     */
    public Map<String, String> getAdapterInfo() {
        Map<String, String> info = new HashMap<>();
        for (Map.Entry<String, AiAdapter> entry : adapterMap.entrySet()) {
            info.put(entry.getKey(), entry.getValue().getAdapterName());
        }
        return info;
    }

    /**
     * 测试指定服务商的连接
     *
     * @param provider AI服务商配置
     * @return 测试结果
     */
    public Map<String, Object> testConnection(AiProvider provider) {
        try {
            AiAdapter adapter = getAdapter(provider);
            return adapter.testConnection(provider);
        } catch (Exception e) {
            log.error("测试AI服务商连接失败: providerCode={}", provider.getProviderCode(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("providerCode", provider.getProviderCode());
            result.put("providerName", provider.getProviderName());
            return result;
        }
    }

    /**
     * 动态注册适配器（主要用于测试）
     *
     * @param providerCode 服务商编码
     * @param adapter 适配器实例
     */
    public void registerAdapter(String providerCode, AiAdapter adapter) {
        adapterMap.put(providerCode.toLowerCase(), adapter);
        log.info("动态注册AI适配器: providerCode={}, adapter={}",
            providerCode, adapter.getAdapterName());
    }

    /**
     * 移除适配器（主要用于测试）
     *
     * @param providerCode 服务商编码
     */
    public void unregisterAdapter(String providerCode) {
        AiAdapter removed = adapterMap.remove(providerCode.toLowerCase());
        if (removed != null) {
            log.info("移除AI适配器: providerCode={}, adapter={}",
                providerCode, removed.getAdapterName());
        }
    }

    /**
     * 获取适配器数量
     *
     * @return 适配器数量
     */
    public int getAdapterCount() {
        return adapterMap.size();
    }
}