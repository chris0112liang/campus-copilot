package com.smartcampus.ai.agent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * AI工具注册中心
 *
 * 管理所有AI工具的注册、查询、执行
 * BaSui说：这是工具的大管家，所有工具都得在这里报到！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class AiToolRegistry {

    /**
     * 工具存储Map（线程安全）
     * key: 工具名称, value: 工具实例
     * BaSui提醒：用ConcurrentHashMap保证线程安全，别tm出并发问题！
     */
    private final Map<String, AiTool> tools = new ConcurrentHashMap<>();

    /**
     * 按分类存储的工具Map
     * key: 分类名称, value: 工具列表
     */
    private final Map<String, List<AiTool>> toolsByCategory = new ConcurrentHashMap<>();

    /**
     * 注册工具
     *
     * BaSui说：工具创建后必须注册，不然AI找不到你！
     *
     * @param tool AI工具
     */
    public void registerTool(AiTool tool) {
        if (tool == null) {
            log.warn("艹！尝试注册空工具，BaSui我不干！");
            return;
        }

        String name = tool.getName();
        if (name == null || name.trim().isEmpty()) {
            log.warn("艹！工具名称为空，这是哪个憨批写的代码？");
            return;
        }

        // 检查是否重复注册
        if (tools.containsKey(name)) {
            log.warn("⚠️ 工具 [{}] 已存在，将覆盖旧的工具实例", name);
        }

        tools.put(name, tool);

        // 按分类存储
        String category = tool.getCategory();
        toolsByCategory.computeIfAbsent(category, k -> new ArrayList<>()).add(tool);

        log.info("✅ 工具 [{}] 注册成功，分类: {}, 敏感操作: {}",
                name, category, tool.isSensitive() ? "是" : "否");
    }

    /**
     * 批量注册工具
     *
     * @param toolList 工具列表
     */
    public void registerTools(List<AiTool> toolList) {
        if (toolList == null || toolList.isEmpty()) {
            log.warn("艹！批量注册的工具列表为空，这是逗BaSui我玩呢？");
            return;
        }

        toolList.forEach(this::registerTool);
        log.info("✅ 批量注册完成，共注册 {} 个工具", toolList.size());
    }

    /**
     * 获取工具
     *
     * BaSui提醒：获取前先检查工具是否存在，别tm空指针！
     *
     * @param name 工具名称
     * @return 工具实例，不存在返回null
     */
    public AiTool getTool(String name) {
        if (name == null || name.trim().isEmpty()) {
            log.warn("艹！工具名称为空，查你妹啊！");
            return null;
        }

        AiTool tool = tools.get(name);
        if (tool == null) {
            log.warn("⚠️ 工具 [{}] 不存在，是不是名字写错了？", name);
        }

        return tool;
    }

    /**
     * 检查工具是否存在
     *
     * @param name 工具名称
     * @return true-存在，false-不存在
     */
    public boolean hasTool(String name) {
        return tools.containsKey(name);
    }

    /**
     * 获取所有工具
     *
     * @return 工具列表
     */
    public List<AiTool> getAllTools() {
        return new ArrayList<>(tools.values());
    }

    /**
     * 获取所有已启用的工具
     *
     * BaSui说：只返回启用的工具，禁用的别tm给AI调用！
     *
     * @return 已启用的工具列表
     */
    public List<AiTool> getEnabledTools() {
        return tools.values().stream()
                .filter(AiTool::isEnabled)
                .collect(Collectors.toList());
    }

    /**
     * 按分类获取工具
     *
     * @param category 分类名称
     * @return 该分类下的工具列表
     */
    public List<AiTool> getToolsByCategory(String category) {
        return toolsByCategory.getOrDefault(category, Collections.emptyList());
    }

    /**
     * 获取所有工具定义（OpenAI格式）
     *
     * 用于传给AI模型，让AI知道有哪些工具可用
     * BaSui说：这是给AI看的菜单，写清楚点！
     *
     * @return 工具定义列表
     */
    public List<ToolDefinition> getAllToolDefinitions() {
        return getEnabledTools().stream()
                .map(ToolDefinition::fromAiTool)
                .collect(Collectors.toList());
    }

    /**
     * 获取指定用户可用的工具定义
     *
     * 根据用户权限过滤工具
     * BaSui强调：学生能看的工具和管理员能看的肯定不一样！
     *
     * @param userId 用户ID
     * @param userPermissions 用户权限列表
     * @return 该用户可用的工具定义列表
     */
    public List<ToolDefinition> getToolDefinitionsForUser(Long userId, Set<String> userPermissions) {
        return getEnabledTools().stream()
                .filter(tool -> hasPermission(tool, userPermissions))
                .map(ToolDefinition::fromAiTool)
                .collect(Collectors.toList());
    }

    /**
     * 检查用户是否有权限使用该工具
     *
     * @param tool 工具
     * @param userPermissions 用户权限集合
     * @return true-有权限，false-无权限
     */
    private boolean hasPermission(AiTool tool, Set<String> userPermissions) {
        String[] requiredPermissions = tool.getRequiredPermissions();

        // 工具不需要额外权限
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            return true;
        }

        // 检查用户是否拥有所需权限
        for (String required : requiredPermissions) {
            if (!userPermissions.contains(required)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 注销工具
     *
     * @param name 工具名称
     */
    public void unregisterTool(String name) {
        AiTool removed = tools.remove(name);
        if (removed != null) {
            // 从分类中移除
            String category = removed.getCategory();
            List<AiTool> categoryTools = toolsByCategory.get(category);
            if (categoryTools != null) {
                categoryTools.remove(removed);
            }
            log.info("✅ 工具 [{}] 已注销", name);
        } else {
            log.warn("⚠️ 工具 [{}] 不存在，无需注销", name);
        }
    }

    /**
     * 获取工具统计信息
     *
     * @return 统计信息Map
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTools", tools.size());
        stats.put("enabledTools", getEnabledTools().size());
        stats.put("sensitiveTools", tools.values().stream()
                .filter(AiTool::isSensitive)
                .count());
        stats.put("categories", toolsByCategory.size());

        // 按分类统计
        Map<String, Integer> categoryStats = new HashMap<>();
        toolsByCategory.forEach((category, toolList) ->
                categoryStats.put(category, toolList.size()));
        stats.put("toolsByCategory", categoryStats);

        return stats;
    }

    /**
     * 清空所有工具（慎用！）
     *
     * BaSui警告：这个方法很危险，别tm乱调用！
     */
    public void clearAll() {
        tools.clear();
        toolsByCategory.clear();
        log.warn("⚠️ 所有工具已清空，这是危险操作！");
    }
}
