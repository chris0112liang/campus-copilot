package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.dto.CreateConfigRequest;
import com.smartcampus.system.dto.UpdateConfigRequest;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.entity.SystemConfigAudit;
import com.smartcampus.system.entity.SystemConfigVersion;
import com.smartcampus.system.service.SystemConfigAuditService;
import com.smartcampus.system.service.SystemConfigService;
import com.smartcampus.system.service.SystemConfigVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

/**
 * 系统配置控制器
 * 
 * <p>动态配置中心API，提供：
 * <ul>
 *   <li>配置查询（自动解密、缓存）</li>
 *   <li>配置管理（创建、更新、删除）</li>
 *   <li>版本管理（查询历史、回滚）</li>
 *   <li>审计查询（变更追踪）</li>
 *   <li>缓存管理（手动刷新）</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "系统配置中心", description = "动态配置管理、版本控制、审计追踪")
@RestController
@RequestMapping("/api/system/config")
@RequiredArgsConstructor
@Slf4j
public class SystemConfigController {

    private final SystemConfigService configService;
    private final SystemConfigVersionService versionService;
    private final SystemConfigAuditService auditService;

    @Operation(summary = "获取配置值", description = "根据配置键和环境获取配置值（自动解密、缓存）")
    @GetMapping("/{configKey}")
    public ApiResult<String> getConfigValue(
            @Parameter(description = "配置键", example = "db.connection.timeout")
            @PathVariable String configKey,
            @Parameter(description = "环境", example = "prod")
            @RequestParam(defaultValue = "prod") String environment) {

        String value = configService.getConfigValue(configKey, environment);
        return ApiResult.success(value);
    }

    @Operation(summary = "查询所有配置", description = "查询所有配置列表，支持按环境筛选")
    @RequirePermission("system:config:query")
    @GetMapping
    public ApiResult<List<SystemConfig>> listConfigs(
            @Parameter(description = "环境筛选", example = "prod")
            @RequestParam(required = false) String environment) {

        List<SystemConfig> configs = configService.list();
        return ApiResult.success(configs);
    }

    @Operation(summary = "根据ID查询配置", description = "根据配置ID查询配置详情")
    @RequirePermission("system:config:query")
    @GetMapping("/id/{configId}")
    public ApiResult<SystemConfig> getConfigById(
            @Parameter(description = "配置ID", example = "1")
            @PathVariable Long configId) {

        SystemConfig config = configService.getById(configId);
        return ApiResult.success(config);
    }

    @Operation(summary = "创建配置", description = "创建新配置，自动创建版本快照和审计记录")
    @RequirePermission("system:config:create")
    @PostMapping
    public ApiResult<Void> createConfig(
            @RequestBody CreateConfigRequest request,
            HttpServletRequest httpRequest) {

        // 构建配置对象
        SystemConfig config = new SystemConfig();
        config.setConfigKey(request.getConfigKey());
        config.setConfigValue(request.getConfigValue());
        config.setConfigDesc(request.getConfigDesc());
        config.setEnvironment(request.getEnvironment());
        config.setIsEncrypted(request.getIsEncrypted());
        config.setIsHotReload(request.getIsHotReload());
        config.setConfigType(request.getConfigType());
        config.setStatus((short) 1);

        // 从SecurityContext获取当前用户信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        configService.createConfig(config, currentUserId, currentUsername,
                request.getChangeReason(), ipAddress, userAgent);

        return ApiResult.success();
    }

    @Operation(summary = "更新配置", description = "更新配置值，支持热更新（立即生效）")
    @RequirePermission("system:config:update")
    @PutMapping("/{configKey}")
    public ApiResult<Void> updateConfig(
            @Parameter(description = "配置键", example = "db.connection.timeout")
            @PathVariable String configKey,
            @Parameter(description = "环境", example = "prod")
            @RequestParam(defaultValue = "prod") String environment,
            @RequestBody UpdateConfigRequest request,
            HttpServletRequest httpRequest) {

        // 从SecurityContext获取当前用户信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");

        configService.updateConfig(configKey, request.getConfigValue(), environment,
                currentUserId, currentUsername, request.getChangeReason(),
                ipAddress, userAgent);

        log.info("配置已更新: {} [{}] by {}", configKey, environment, currentUsername);
        return ApiResult.success();
    }

    @Operation(summary = "删除配置", description = "删除配置（物理删除）")
    @RequirePermission("system:config:delete")
    @DeleteMapping("/{configId}")
    public ApiResult<Void> deleteConfig(
            @Parameter(description = "配置ID", example = "1")
            @PathVariable Long configId,
            HttpServletRequest httpRequest) {

        // 记录删除审计
        SystemConfig config = configService.getById(configId);
        if (config != null) {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String currentUsername = SecurityUtils.getCurrentUsername();
            String ipAddress = getClientIp(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            // 记录删除审计日志
            auditService.recordAudit(
                configId,
                "DELETE",
                config.getConfigValue(),
                null,
                "删除配置: " + config.getConfigKey(),
                currentUserId,
                currentUsername,
                ipAddress,
                userAgent
            );
        }

        configService.removeById(configId);
        log.info("配置已删除: configId={}", configId);
        return ApiResult.success();
    }

    @Operation(summary = "刷新缓存", description = "手动刷新配置缓存，使最新值立即生效")
    @RequirePermission("system:config:refresh")
    @PostMapping("/{configKey}/refresh")
    public ApiResult<Void> refreshCache(
            @Parameter(description = "配置键", example = "db.connection.timeout")
            @PathVariable String configKey,
            @Parameter(description = "环境", example = "prod")
            @RequestParam(defaultValue = "prod") String environment) {

        configService.refreshCache(configKey, environment);
        log.info("配置缓存已刷新: {} [{}]", configKey, environment);
        return ApiResult.success();
    }

    @Operation(summary = "查询版本历史", description = "查询配置的所有历史版本（按版本号降序）")
    @RequirePermission("system:config:query")
    @GetMapping("/{configId}/versions")
    public ApiResult<List<SystemConfigVersion>> getVersionHistory(
            @Parameter(description = "配置ID", example = "1")
            @PathVariable Long configId) {

        List<SystemConfigVersion> versions = versionService.getVersionHistory(configId);
        return ApiResult.success(versions);
    }

    @Operation(summary = "回滚配置", description = "回滚到指定版本，自动创建新版本快照")
    @RequirePermission("system:config:rollback")
    @PostMapping("/{configId}/rollback")
    public ApiResult<Void> rollbackConfig(
            @Parameter(description = "配置ID", example = "1")
            @PathVariable Long configId,
            @Parameter(description = "目标版本号", example = "1")
            @RequestParam Integer versionNumber,
            @Parameter(description = "回滚原因", example = "功能异常，回滚到稳定版本")
            @RequestParam String reason) {

        // 从SecurityContext获取当前用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();

        versionService.rollbackToVersion(configId, versionNumber, currentUserId, reason);
        log.info("配置已回滚: configId={}, 回滚到版本{}", configId, versionNumber);
        return ApiResult.success();
    }

    @Operation(summary = "查询审计日志", description = "查询配置的所有变更审计记录（按时间降序）")
    @RequirePermission("system:config:query")
    @GetMapping("/{configId}/audits")
    public ApiResult<List<SystemConfigAudit>> getAuditLogs(
            @Parameter(description = "配置ID", example = "1")
            @PathVariable Long configId) {

        List<SystemConfigAudit> audits = auditService.getAuditsByConfigId(configId);
        return ApiResult.success(audits);
    }

    @Operation(summary = "按操作人查询审计", description = "查询指定操作人的所有配置变更记录")
    @RequirePermission("system:config:query")
    @GetMapping("/audits/operator/{operatorId}")
    public ApiResult<List<SystemConfigAudit>> getAuditsByOperator(
            @Parameter(description = "操作人ID", example = "1")
            @PathVariable Long operatorId) {

        List<SystemConfigAudit> audits = auditService.getAuditsByOperator(operatorId);
        return ApiResult.success(audits);
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
