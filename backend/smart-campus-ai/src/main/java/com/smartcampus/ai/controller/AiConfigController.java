package com.smartcampus.ai.controller;

import com.smartcampus.ai.dto.AiConfigDTO;
import com.smartcampus.ai.entity.AiConfig;
import com.smartcampus.ai.service.AiConfigService;
import com.smartcampus.ai.vo.AiConfigVO;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI配置管理Controller
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/config")
@Tag(name = "AI配置管理", description = "AI配置管理相关接口")
@RequiredArgsConstructor
public class AiConfigController {

    private final AiConfigService configService;

    /**
     * 分页查询配置列表
     *
     * @param pageNum     页码
     * @param pageSize    页大小
     * @param keyword     关键词搜索
     * @param configGroup 配置分组筛选
     * @param configType  配置类型筛选
     * @param environment 环境筛选
     * @param status      状态筛选
     * @return 分页结果
     */
    @Operation(summary = "分页查询配置列表", description = "支持多条件筛选配置列表")
    @RequirePermission("ai:config:query")
    @GetMapping("/page")
    public ApiResult<PageResult<AiConfigVO>> getConfigPage(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "关键词搜索") @RequestParam(required = false) String keyword,
            @Parameter(description = "配置分组筛选") @RequestParam(required = false) String configGroup,
            @Parameter(description = "配置类型筛选") @RequestParam(required = false) String configType,
            @Parameter(description = "环境筛选") @RequestParam(required = false) String environment,
            @Parameter(description = "状态筛选") @RequestParam(required = false) Short status) {

        List<AiConfig> configs;

        // 按环境筛选
        if (StringUtils.hasText(environment)) {
            configs = configService.listConfigsByEnvironment(environment);
        } else {
            configs = configService.listConfigs();
        }

        // 分组筛选
        if (StringUtils.hasText(configGroup)) {
            configs = configs.stream()
                    .filter(c -> configGroup.equals(c.getConfigGroup()))
                    .collect(Collectors.toList());
        }

        // 类型筛选
        if (StringUtils.hasText(configType)) {
            configs = configs.stream()
                    .filter(c -> configType.equals(c.getConfigType()))
                    .collect(Collectors.toList());
        }

        // 状态筛选
        if (status != null) {
            configs = configs.stream()
                    .filter(c -> status.equals(c.getStatus()))
                    .collect(Collectors.toList());
        }

        // 关键词筛选
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchTerm = keyword.trim().toLowerCase();
            configs = configs.stream()
                    .filter(c -> c.getConfigKey().toLowerCase().contains(searchTerm) ||
                               (c.getDescription() != null && c.getDescription().toLowerCase().contains(searchTerm)))
                    .collect(Collectors.toList());
        }

        // 分页
        int total = configs.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<AiConfig> pageConfigs = start < total ? configs.subList(start, end) : List.of();

        // 转换为VO
        List<AiConfigVO> voList = pageConfigs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageResult<AiConfigVO> pageResult = PageResult.of(voList, (long) total);

        return ApiResult.success(pageResult);
    }

    /**
     * 获取所有配置列表
     *
     * @return 配置列表
     */
    @Operation(summary = "获取所有配置列表", description = "获取所有配置列表，不分页")
    @RequirePermission("ai:config:query")
    @GetMapping("/list")
    public ApiResult<List<AiConfigVO>> getConfigList() {
        List<AiConfig> configs = configService.listConfigs();
        List<AiConfigVO> voList = configs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 根据分组获取配置列表
     *
     * @param configGroup 配置分组
     * @return 配置列表
     */
    @Operation(summary = "根据分组获取配置列表", description = "获取指定分组的配置列表")
    @RequirePermission("ai:config:query")
    @GetMapping("/group/{configGroup}")
    public ApiResult<List<AiConfigVO>> getConfigsByGroup(
            @Parameter(description = "配置分组") @PathVariable String configGroup) {
        List<AiConfig> configs = configService.listConfigsByGroup(configGroup);
        List<AiConfigVO> voList = configs.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 根据配置键获取配置
     *
     * @param configKey 配置键
     * @return 配置值
     */
    @Operation(summary = "获取配置值", description = "根据配置键获取配置值")
    @RequirePermission("ai:config:query")
    @GetMapping("/{configKey}")
    public ApiResult<String> getConfig(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        String value = configService.getConfig(configKey);
        return ApiResult.success(value);
    }

    /**
     * 根据ID获取配置详情
     *
     * @param id 配置ID
     * @return 配置详情
     */
    @Operation(summary = "获取配置详情", description = "根据ID获取配置详细信息")
    @RequirePermission("ai:config:query")
    @GetMapping("/detail/{id}")
    public ApiResult<AiConfigVO> getConfigById(
            @Parameter(description = "配置ID") @PathVariable Long id) {
        AiConfig config = configService.getConfigById(id);
        if (config == null) {
            return ApiResult.error("配置不存在");
        }
        return ApiResult.success(convertToVO(config));
    }

    /**
     * 创建配置
     *
     * @param configDTO 配置信息
     * @return 创建的配置ID
     */
    @Operation(summary = "创建配置", description = "创建新的AI配置")
    @RequirePermission("ai:config:create")
    @PostMapping
    public ApiResult<Long> createConfig(@Valid @RequestBody AiConfigDTO configDTO) {
        try {
            AiConfig config = convertToEntity(configDTO);
            Long configId = configService.createConfig(config);
            return ApiResult.success(configId);
        } catch (Exception e) {
            log.error("创建AI配置失败", e);
            return ApiResult.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新配置
     *
     * @param id        配置ID
     * @param configDTO 配置信息
     * @return 操作结果
     */
    @Operation(summary = "更新配置", description = "更新AI配置信息")
    @RequirePermission("ai:config:update")
    @PutMapping("/{id}")
    public ApiResult<Void> updateConfig(
            @Parameter(description = "配置ID") @PathVariable Long id,
            @Valid @RequestBody AiConfigDTO configDTO) {
        try {
            AiConfig config = convertToEntity(configDTO);
            config.setId(id);
            boolean success = configService.updateConfig(config);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新AI配置失败: id={}", id, e);
            return ApiResult.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 设置配置值
     *
     * @param configKey   配置键
     * @param configValue 配置值
     * @return 操作结果
     */
    @Operation(summary = "设置配置值", description = "快速设置配置值")
    @RequirePermission("ai:config:update")
    @PutMapping("/value/{configKey}")
    public ApiResult<Void> setConfig(
            @Parameter(description = "配置键") @PathVariable String configKey,
            @Parameter(description = "配置值") @RequestParam String configValue) {
        try {
            boolean success = configService.setConfig(configKey, configValue);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("设置失败");
            }
        } catch (Exception e) {
            log.error("设置AI配置失败: configKey={}", configKey, e);
            return ApiResult.error("设置失败: " + e.getMessage());
        }
    }

    /**
     * 批量设置配置
     *
     * @param configs 配置键值对
     * @return 操作结果
     */
    @Operation(summary = "批量设置配置", description = "批量设置多个配置值")
    @RequirePermission("ai:config:update")
    @PostMapping("/batch")
    public ApiResult<Void> batchSetConfigs(@RequestBody Map<String, String> configs) {
        try {
            boolean success = configService.batchSetConfigs(configs);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("批量设置失败");
            }
        } catch (Exception e) {
            log.error("批量设置AI配置失败", e);
            return ApiResult.error("批量设置失败: " + e.getMessage());
        }
    }

    /**
     * 删除配置
     *
     * @param id 配置ID
     * @return 操作结果
     */
    @Operation(summary = "删除配置", description = "删除指定的AI配置")
    @RequirePermission("ai:config:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteConfig(
            @Parameter(description = "配置ID") @PathVariable Long id) {
        try {
            boolean success = configService.deleteConfig(id);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除AI配置失败: id={}", id, e);
            return ApiResult.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置键删除配置
     *
     * @param configKey 配置键
     * @return 操作结果
     */
    @Operation(summary = "根据配置键删除配置", description = "根据配置键删除配置")
    @RequirePermission("ai:config:delete")
    @DeleteMapping("/key/{configKey}")
    public ApiResult<Void> deleteConfigByKey(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        try {
            boolean success = configService.deleteConfigByKey(configKey);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除AI配置失败: configKey={}", configKey, e);
            return ApiResult.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除配置
     *
     * @param ids 配置ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除配置", description = "批量删除AI配置")
    @RequirePermission("ai:config:delete")
    @DeleteMapping("/batch")
    public ApiResult<Void> batchDeleteConfigs(@RequestBody List<Long> ids) {
        try {
            boolean success = configService.batchDeleteConfigs(ids);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除AI配置失败: ids={}", ids, e);
            return ApiResult.error("批量删除失败: " + e.getMessage());
        }
    }

    /**
     * 更新配置状态
     *
     * @param id     配置ID
     * @param status 状态
     * @return 操作结果
     */
    @Operation(summary = "更新配置状态", description = "启用或禁用AI配置")
    @RequirePermission("ai:config:update")
    @PutMapping("/{id}/status")
    public ApiResult<Void> updateConfigStatus(
            @Parameter(description = "配置ID") @PathVariable Long id,
            @Parameter(description = "状态", example = "1") @RequestParam Short status) {
        try {
            boolean success = configService.updateConfigStatus(id, status);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新AI配置状态失败: id={}, status={}", id, status, e);
            return ApiResult.error("状态更新失败: " + e.getMessage());
        }
    }

    /**
     * 验证配置值
     *
     * @param configKey   配置键
     * @param configValue 配置值
     * @return 验证结果
     */
    @Operation(summary = "验证配置值", description = "验证配置值是否符合规则")
    @RequirePermission("ai:config:validate")
    @PostMapping("/validate")
    public ApiResult<Map<String, Object>> validateConfig(
            @Parameter(description = "配置键") @RequestParam String configKey,
            @Parameter(description = "配置值") @RequestParam String configValue) {
        try {
            Map<String, Object> result = configService.validateConfigValue(configKey, configValue);
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("验证AI配置失败: configKey={}", configKey, e);
            return ApiResult.error("验证失败: " + e.getMessage());
        }
    }

    /**
     * 重置配置到默认值
     *
     * @param configKey 配置键
     * @return 操作结果
     */
    @Operation(summary = "重置配置到默认值", description = "将配置重置为默认值")
    @RequirePermission("ai:config:reset")
    @PutMapping("/reset/{configKey}")
    public ApiResult<Void> resetConfigToDefault(
            @Parameter(description = "配置键") @PathVariable String configKey) {
        try {
            boolean success = configService.resetConfigToDefault(configKey);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("重置失败");
            }
        } catch (Exception e) {
            log.error("重置AI配置失败: configKey={}", configKey, e);
            return ApiResult.error("重置失败: " + e.getMessage());
        }
    }

    /**
     * 获取配置分组列表
     *
     * @return 配置分组列表
     */
    @Operation(summary = "获取配置分组列表", description = "获取所有配置分组")
    @RequirePermission("ai:config:query")
    @GetMapping("/groups")
    public ApiResult<List<String>> getConfigGroups() {
        List<String> groups = configService.getConfigGroups();
        return ApiResult.success(groups);
    }

    /**
     * 导出配置
     *
     * @param configGroup 配置分组（可选）
     * @return 配置数据
     */
    @Operation(summary = "导出配置", description = "导出AI配置（不包含敏感信息）")
    @RequirePermission("ai:config:export")
    @GetMapping("/export")
    public ApiResult<Map<String, Object>> exportConfigs(
            @Parameter(description = "配置分组") @RequestParam(required = false) String configGroup) {
        try {
            Map<String, Object> configData = configService.exportConfigs(configGroup);
            return ApiResult.success(configData);
        } catch (Exception e) {
            log.error("导出AI配置失败", e);
            return ApiResult.error("导出失败: " + e.getMessage());
        }
    }

    /**
     * 导入配置
     *
     * @param configData 配置数据
     * @param overwrite  是否覆盖已存在的配置
     * @return 导入结果
     */
    @Operation(summary = "导入配置", description = "导入AI配置")
    @RequirePermission("ai:config:import")
    @PostMapping("/import")
    public ApiResult<Map<String, Object>> importConfigs(
            @RequestBody Map<String, Object> configData,
            @Parameter(description = "是否覆盖已存在的配置") @RequestParam(defaultValue = "false") boolean overwrite) {
        try {
            Map<String, Object> result = configService.importConfigs(configData, overwrite);
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("导入AI配置失败", e);
            return ApiResult.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 获取配置变更历史
     *
     * @param configKey 配置键
     * @param limit    限制数量
     * @return 变更历史
     */
    @Operation(summary = "获取配置变更历史", description = "获取配置的变更历史记录")
    @RequirePermission("ai:config:history")
    @GetMapping("/{configKey}/history")
    public ApiResult<List<Map<String, Object>>> getConfigChangeHistory(
            @Parameter(description = "配置键") @PathVariable String configKey,
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<Map<String, Object>> history = configService.getConfigChangeHistory(configKey, limit);
            return ApiResult.success(history);
        } catch (Exception e) {
            log.error("获取AI配置变更历史失败: configKey={}", configKey, e);
            return ApiResult.error("获取历史失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO
     */
    private AiConfigVO convertToVO(AiConfig config) {
        AiConfigVO vo = new AiConfigVO();
        BeanUtils.copyProperties(config, vo);

        // 状态描述
        vo.setStatusDesc(config.getStatus() != null && config.getStatus() == 1 ? "启用" : "禁用");

        // 配置类型描述
        vo.setConfigTypeDesc(getConfigTypeDesc(config.getConfigType()));

        // 敏感配置处理
        if (config.isSensitiveConfig()) {
            vo.setConfigValue(config.getMaskedValue());
            vo.setShowOriginalValue(false);
        } else {
            vo.setShowOriginalValue(true);
        }

        // 系统配置判断
        vo.setIsSystemConfig(config.getConfigKey().startsWith("ai_config_migration_") ||
                            config.isReadonlyConfig());

        // 时间描述
        if (config.getUpdateTime() != null) {
            vo.setUpdatedTimeDesc(formatTime(config.getUpdateTime()));
        }

        // 验证规则描述
        if (StringUtils.hasText(config.getValidationRules())) {
            vo.setValidationRulesDesc(formatValidationRules(config.getValidationRules()));
        }

        return vo;
    }

    /**
     * 转换为实体
     */
    private AiConfig convertToEntity(AiConfigDTO dto) {
        AiConfig config = new AiConfig();
        BeanUtils.copyProperties(dto, config);
        return config;
    }

    /**
     * 获取配置类型描述
     */
    private String getConfigTypeDesc(String configType) {
        if (configType == null) {
            return "字符串";
        }
        return switch (configType) {
            case "string" -> "字符串";
            case "number" -> "数字";
            case "boolean" -> "布尔值";
            case "json" -> "JSON";
            case "secret" -> "敏感信息";
            default -> configType;
        };
    }

    /**
     * 格式化时间
     */
    private String formatTime(java.time.LocalDateTime time) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.Duration duration = java.time.Duration.between(time, now);

        if (duration.toMinutes() < 1) {
            return "刚刚";
        } else if (duration.toHours() < 1) {
            return duration.toMinutes() + "分钟前";
        } else if (duration.toDays() < 1) {
            return duration.toHours() + "小时前";
        } else {
            return duration.toDays() + "天前";
        }
    }

    /**
     * 格式化验证规则
     * 
     * 说明：此方法用于简单的规则描述展示，不是完整的JSON解析
     * 实际验证规则的执行由前端或专门的验证器处理
     * 
     * @param rules 验证规则字符串（可能是JSON格式）
     * @return 规则描述
     */
    private String formatValidationRules(String rules) {
        if (rules == null || rules.trim().isEmpty()) {
            return "无验证规则";
        }
        
        try {
            // 简单的规则识别（用于展示描述，非完整解析）
            // 如需完整JSON解析，可使用以下方式：
            // JSONObject jsonObj = JSONObject.parseObject(rules);
            // return jsonObj.getString("description");
            
            if (rules.contains("min") && rules.contains("max")) {
                return "数值范围限制";
            } else if (rules.contains("pattern")) {
                return "格式验证";
            } else if (rules.contains("required")) {
                return "必填验证";
            } else if (rules.contains("length")) {
                return "长度限制";
            } else {
                return "自定义验证规则";
            }
        } catch (Exception e) {
            log.warn("格式化验证规则失败: {}", e.getMessage());
            return "验证规则";
        }
    }
}