package com.smartcampus.ai.controller;

import com.smartcampus.ai.dto.AiProviderDTO;
import com.smartcampus.ai.entity.AiProvider;
import com.smartcampus.ai.service.AiProviderService;
import com.smartcampus.ai.vo.AiProviderVO;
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
 * AI服务商管理Controller
 *
 * @author BaSui 
 * @date 2025-10-10
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/providers")
@Tag(name = "AI服务商管理", description = "AI服务商管理相关接口")
@RequiredArgsConstructor
public class AiProviderController {

    private final AiProviderService providerService;

    /**
     * 分页查询服务商列表
     *
     * @param pageNum  页码
     * @param pageSize 页大小
     * @param keyword  关键词搜索
     * @param status   状态筛选
     * @return 分页结果
     */
    @Operation(summary = "分页查询服务商列表", description = "支持关键词搜索和状态筛选")
    @RequirePermission("ai:provider:query")
    @GetMapping("/page")
    public ApiResult<PageResult<AiProviderVO>> getProviderPage(
            @Parameter(description = "页码", example = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "页大小", example = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "关键词搜索") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态筛选") @RequestParam(required = false) Short status) {

        List<AiProvider> providers = providerService.listProviders();

        // 关键词筛选
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchTerm = keyword.trim().toLowerCase();
            providers = providers.stream()
                    .filter(p -> p.getProviderCode().toLowerCase().contains(searchTerm) ||
                               p.getProviderName().toLowerCase().contains(searchTerm) ||
                               (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchTerm)))
                    .collect(Collectors.toList());
        }

        // 状态筛选
        if (status != null) {
            providers = providers.stream()
                    .filter(p -> status.equals(p.getStatus()))
                    .collect(Collectors.toList());
        }

        // 分页
        int total = providers.size();
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<AiProvider> pageProviders = start < total ? providers.subList(start, end) : List.of();

        // 转换为VO
        List<AiProviderVO> voList = pageProviders.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageResult<AiProviderVO> pageResult = PageResult.of(voList, (long) total);

        return ApiResult.success(pageResult);
    }

    /**
     * 获取所有服务商列表
     *
     * @return 服务商列表
     */
    @Operation(summary = "获取所有服务商列表", description = "获取所有服务商列表，不分页")
    @RequirePermission("ai:provider:query")
    @GetMapping("/list")
    public ApiResult<List<AiProviderVO>> getProviderList() {
        List<AiProvider> providers = providerService.listProviders();
        List<AiProviderVO> voList = providers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 获取可用服务商列表
     *
     * @return 可用服务商列表
     */
    @Operation(summary = "获取可用服务商列表", description = "获取状态为启用的服务商列表")
    @RequirePermission("ai:provider:query")
    @GetMapping("/available")
    public ApiResult<List<AiProviderVO>> getAvailableProviders() {
        List<AiProvider> providers = providerService.listAvailableProviders();
        List<AiProviderVO> voList = providers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 根据ID获取服务商详情
     *
     * @param id 服务商ID
     * @return 服务商详情
     */
    @Operation(summary = "获取服务商详情", description = "根据ID获取服务商详细信息")
    @RequirePermission("ai:provider:query")
    @GetMapping("/{id}")
    public ApiResult<AiProviderVO> getProviderById(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        AiProvider provider = providerService.getProviderById(id);
        if (provider == null) {
            return ApiResult.error("服务商不存在");
        }
        return ApiResult.success(convertToVO(provider));
    }

    /**
     * 创建服务商
     *
     * @param providerDTO 服务商信息
     * @return 创建的服务商ID
     */
    @Operation(summary = "创建服务商", description = "创建新的AI服务商")
    @RequirePermission("ai:provider:create")
    @PostMapping
    public ApiResult<Long> createProvider(@Valid @RequestBody AiProviderDTO providerDTO) {
        try {
            AiProvider provider = convertToEntity(providerDTO);
            Long providerId = providerService.createProvider(provider);
            return ApiResult.success(providerId);
        } catch (Exception e) {
            log.error("创建AI服务商失败", e);
            return ApiResult.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 更新服务商
     *
     * @param id          服务商ID
     * @param providerDTO 服务商信息
     * @return 操作结果
     */
    @Operation(summary = "更新服务商", description = "更新AI服务商信息")
    @RequirePermission("ai:provider:update")
    @PutMapping("/{id}")
    public ApiResult<Void> updateProvider(
            @Parameter(description = "服务商ID") @PathVariable Long id,
            @Valid @RequestBody AiProviderDTO providerDTO) {
        try {
            AiProvider provider = convertToEntity(providerDTO);
            provider.setId(id);
            boolean success = providerService.updateProvider(provider);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新AI服务商失败: id={}", id, e);
            return ApiResult.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 删除服务商
     *
     * @param id 服务商ID
     * @return 操作结果
     */
    @Operation(summary = "删除服务商", description = "删除指定的AI服务商")
    @RequirePermission("ai:provider:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteProvider(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            boolean success = providerService.deleteProvider(id);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除AI服务商失败: id={}", id, e);
            return ApiResult.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除服务商
     *
     * @param ids 服务商ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除服务商", description = "批量删除AI服务商")
    @RequirePermission("ai:provider:delete")
    @DeleteMapping("/batch")
    public ApiResult<Void> batchDeleteProviders(@RequestBody List<Long> ids) {
        try {
            boolean success = providerService.batchDeleteProviders(ids);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除AI服务商失败: ids={}", ids, e);
            return ApiResult.error("批量删除失败: " + e.getMessage());
        }
    }

    /**
     * 更新服务商状态
     *
     * @param id     服务商ID
     * @param status 状态
     * @return 操作结果
     */
    @Operation(summary = "更新服务商状态", description = "启用或禁用AI服务商")
    @RequirePermission("ai:provider:update")
    @PutMapping("/{id}/status")
    public ApiResult<Void> updateProviderStatus(
            @Parameter(description = "服务商ID") @PathVariable Long id,
            @Parameter(description = "状态", example = "1") @RequestParam Short status) {
        try {
            boolean success = providerService.updateProviderStatus(id, status);
            if (success) {
                return ApiResult.success();
            } else {
                return ApiResult.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新AI服务商状态失败: id={}, status={}", id, status, e);
            return ApiResult.error("状态更新失败: " + e.getMessage());
        }
    }

    /**
     * 测试服务商连接
     *
     * @param id 服务商ID
     * @return 测试结果
     */
    @Operation(summary = "测试服务商连接", description = "测试AI服务商的API连接是否正常")
    @RequirePermission("ai:provider:test")
    @PostMapping("/{id}/test-connection")
    public ApiResult<Map<String, Object>> testProviderConnection(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            Map<String, Object> result = providerService.testProviderConnection(id);
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("测试AI服务商连接失败: id={}", id, e);
            return ApiResult.error("连接测试失败: " + e.getMessage());
        }
    }

    /**
     * 同步服务商模型列表
     *
     * @param id 服务商ID
     * @return 同步结果
     */
    @Operation(summary = "同步服务商模型列表", description = "从服务商API获取最新的模型列表并同步到数据库")
    @RequirePermission("ai:provider:sync")
    @PostMapping("/{id}/sync-models")
    public ApiResult<Map<String, Object>> syncProviderModels(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            Map<String, Object> result = providerService.syncProviderModels(id);
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("同步AI服务商模型失败: id={}", id, e);
            return ApiResult.error("模型同步失败: " + e.getMessage());
        }
    }

    /**
     * 获取服务商的模型列表
     *
     * @param id 服务商ID
     * @return 模型列表
     */
    @Operation(summary = "获取服务商模型列表", description = "获取指定AI服务商的所有模型")
    @RequirePermission("ai:provider:query")
    @GetMapping("/{id}/models")
    public ApiResult<List<Map<String, Object>>> getProviderModels(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            List<?> models = providerService.getProviderModels(id);
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> modelList = (List<Map<String, Object>>) models;
            return ApiResult.success(modelList);
        } catch (Exception e) {
            log.error("获取AI服务商模型失败: id={}", id, e);
            return ApiResult.error("获取模型失败: " + e.getMessage());
        }
    }

    /**
     * 路径自动补全
     *
     * @param providerCode 服务商编码
     * @param endpointType 端点类型
     * @return 补全的路径
     */
    @Operation(summary = "路径自动补全", description = "根据服务商编码自动补全API端点路径")
    @RequirePermission("ai:provider:query")
    @GetMapping("/autocomplete-endpoint")
    public ApiResult<String> autoCompleteEndpoint(
            @Parameter(description = "服务商编码", example = "openai") @RequestParam String providerCode,
            @Parameter(description = "端点类型", example = "chat") @RequestParam(required = false) String endpointType) {
        try {
            String endpoint = providerService.autoCompleteEndpoint(providerCode, endpointType);
            return ApiResult.success(endpoint);
        } catch (Exception e) {
            log.error("路径自动补全失败: providerCode={}, endpointType={}", providerCode, endpointType, e);
            return ApiResult.error("路径补全失败: " + e.getMessage());
        }
    }

    /**
     * 获取服务商统计信息
     *
     * @param id 服务商ID
     * @return 统计信息
     */
    @Operation(summary = "获取服务商统计信息", description = "获取AI服务商的使用统计信息")
    @RequirePermission("ai:provider:query")
    @GetMapping("/{id}/statistics")
    public ApiResult<Map<String, Object>> getProviderStatistics(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            Map<String, Object> statistics = providerService.getProviderStatistics(id);
            return ApiResult.success(statistics);
        } catch (Exception e) {
            log.error("获取AI服务商统计信息失败: id={}", id, e);
            return ApiResult.error("获取统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 导出服务商配置
     *
     * @param id 服务商ID
     * @return 配置信息
     */
    @Operation(summary = "导出服务商配置", description = "导出AI服务商的配置信息（不包含敏感信息）")
    @RequirePermission("ai:provider:export")
    @GetMapping("/{id}/export")
    public ApiResult<Map<String, Object>> exportProviderConfig(
            @Parameter(description = "服务商ID") @PathVariable Long id) {
        try {
            Map<String, Object> config = providerService.exportProviderConfig(id);
            return ApiResult.success(config);
        } catch (Exception e) {
            log.error("导出AI服务商配置失败: id={}", id, e);
            return ApiResult.error("导出配置失败: " + e.getMessage());
        }
    }

    /**
     * 导入服务商配置
     *
     * @param configData 配置数据
     * @return 导入结果
     */
    @Operation(summary = "导入服务商配置", description = "导入AI服务商的配置信息")
    @RequirePermission("ai:provider:import")
    @PostMapping("/import")
    public ApiResult<Map<String, Object>> importProviderConfig(@RequestBody Map<String, Object> configData) {
        try {
            Map<String, Object> result = providerService.importProviderConfig(configData);
            return ApiResult.success(result);
        } catch (Exception e) {
            log.error("导入AI服务商配置失败", e);
            return ApiResult.error("导入配置失败: " + e.getMessage());
        }
    }

    /**
     * 转换为VO
     */
    private AiProviderVO convertToVO(AiProvider provider) {
        AiProviderVO vo = new AiProviderVO();
        BeanUtils.copyProperties(provider, vo);

        // 状态描述
        vo.setStatusDesc(provider.getStatus() != null && provider.getStatus() == 1 ? "启用" : "禁用");

        // 解析功能列表
        if (provider.getCapabilities() != null) {
            try {
                // 简单的JSON数组解析
                String capabilities = provider.getCapabilities();
                capabilities = capabilities.replace("[", "").replace("]", "").replace("\"", "");
                vo.setCapabilitiesList(List.of(capabilities.split(",")));
            } catch (Exception e) {
                vo.setCapabilitiesList(List.of());
            }
        }

        // 完整URL
        vo.setFullApiUrl(provider.getFullApiUrl());
        vo.setFullModelsUrl(provider.getFullModelsUrl());

        // 是否可用
        vo.setAvailable(provider.isAvailable());

        // 是否有API密钥
        vo.setHasApiKey(providerService.getProviderApiKey(provider.getProviderCode()) != null);

        // 统计信息
        Map<String, Object> statistics = providerService.getProviderStatistics(provider.getId());
        if (statistics != null) {
            vo.setModelCount((Integer) statistics.getOrDefault("totalModels", 0));
            vo.setActiveModelCount((Integer) statistics.getOrDefault("activeModels", 0));
            vo.setTotalRequests((Long) statistics.getOrDefault("totalRequests", 0L));
            vo.setSuccessRate((Double) statistics.getOrDefault("successRate", 0.0));
            vo.setAvgResponseTime((Double) statistics.getOrDefault("avgResponseTime", 0.0));
        }

        return vo;
    }

    /**
     * 转换为实体
     */
    private AiProvider convertToEntity(AiProviderDTO dto) {
        AiProvider provider = new AiProvider();
        BeanUtils.copyProperties(dto, provider);
        return provider;
    }
}