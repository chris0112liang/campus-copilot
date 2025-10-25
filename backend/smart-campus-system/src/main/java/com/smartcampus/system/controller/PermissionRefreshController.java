package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.system.service.PermissionCacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Set;

/**
 * 权限刷新控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 动态权限加载功能 - 权限缓存刷新API
 */
@Tag(name = "权限刷新管理", description = "动态权限加载、权限缓存刷新功能")
@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionRefreshController {

    private final PermissionCacheService permissionCacheService;

    /**
     * 刷新单个用户权限
     */
    @Operation(summary = "刷新单个用户权限", description = "清除用户的权限缓存，下次访问时重新加载")
    @PostMapping("/refresh/user/{userId}")
    @RequirePermission("system:permission:refresh")
    @OperationLog(module = "权限管理", description = "刷新用户权限", type = "UPDATE")
    public ApiResult<Void> refreshUserPermissions(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        permissionCacheService.refreshUserPermissions(userId);
        return ApiResult.success();
    }

    /**
     * 批量刷新用户权限
     */
    @Operation(summary = "批量刷新用户权限", description = "批量清除多个用户的权限缓存")
    @PostMapping("/refresh/users")
    @RequirePermission("system:permission:refresh")
    @OperationLog(module = "权限管理", description = "批量刷新用户权限", type = "UPDATE")
    public ApiResult<Void> batchRefreshUserPermissions(
            @RequestBody List<Long> userIds) {
        permissionCacheService.batchRefreshUserPermissions(userIds);
        return ApiResult.success();
    }

    /**
     * 刷新角色相关用户权限
     */
    @Operation(summary = "刷新角色相关用户权限", description = "角色权限变更时，刷新该角色下所有用户的权限缓存")
    @PostMapping("/refresh/role/{roleId}")
    @RequirePermission("system:permission:refresh")
    @OperationLog(module = "权限管理", description = "刷新角色相关用户权限", type = "UPDATE")
    public ApiResult<Void> refreshRoleUsersPermissions(
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        permissionCacheService.refreshRoleUsersPermissions(roleId);
        return ApiResult.success();
    }

    /**
     * 刷新菜单相关用户权限
     */
    @Operation(summary = "刷新菜单相关用户权限", description = "菜单权限变更时，刷新包含该菜单的所有角色用户的权限缓存")
    @PostMapping("/refresh/menu/{menuId}")
    @RequirePermission("system:permission:refresh")
    @OperationLog(module = "权限管理", description = "刷新菜单相关用户权限", type = "UPDATE")
    public ApiResult<Void> refreshMenuUsersPermissions(
            @Parameter(description = "菜单ID") @PathVariable Long menuId) {
        permissionCacheService.refreshMenuUsersPermissions(menuId);
        return ApiResult.success();
    }

    /**
     * 刷新用户组相关用户权限
     */
    @Operation(summary = "刷新用户组相关用户权限", description = "用户组权限变更时，刷新该用户组下所有用户的权限缓存")
    @PostMapping("/refresh/user-group/{userGroupId}")
    @RequirePermission("system:permission:refresh")
    @OperationLog(module = "权限管理", description = "刷新用户组相关用户权限", type = "UPDATE")
    public ApiResult<Void> refreshUserGroupPermissions(
            @Parameter(description = "用户组ID") @PathVariable Long userGroupId) {
        permissionCacheService.refreshUserGroupPermissions(userGroupId);
        return ApiResult.success();
    }

    /**
     * 刷新所有用户权限（慎用）
     */
    @Operation(summary = "刷新所有用户权限", description = "清空所有用户的权限缓存，慎用！")
    @PostMapping("/refresh/all")
    @RequirePermission("system:permission:refresh:all")
    @OperationLog(module = "权限管理", description = "刷新所有用户权限", type = "UPDATE")
    public ApiResult<Void> refreshAllUsersPermissions() {
        permissionCacheService.refreshAllUsersPermissions();
        return ApiResult.success();
    }

    /**
     * 查询用户权限缓存
     */
    @Operation(summary = "查询用户权限缓存", description = "查询指定用户的权限缓存内容，用于调试")
    @GetMapping("/cache/user/{userId}")
    @RequirePermission("system:permission:query")
    public ApiResult<Set<String>> getUserPermissions(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        Set<String> permissions = permissionCacheService.getUserPermissions(userId);
        return ApiResult.success(permissions);
    }

    /**
     * 检查用户权限缓存是否存在
     */
    @Operation(summary = "检查权限缓存是否存在", description = "检查指定用户的权限缓存是否存在")
    @GetMapping("/cache/user/{userId}/exists")
    @RequirePermission("system:permission:query")
    public ApiResult<Boolean> hasCache(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        boolean exists = permissionCacheService.hasCache(userId);
        return ApiResult.success(exists);
    }

    /**
     * 清除所有权限缓存
     */
    @Operation(summary = "清除所有权限缓存", description = "系统维护时使用，清除所有权限缓存")
    @DeleteMapping("/cache/all")
    @RequirePermission("system:permission:refresh:all")
    @OperationLog(module = "权限管理", description = "清除所有权限缓存", type = "DELETE")
    public ApiResult<Void> clearAllCache() {
        permissionCacheService.clearAllCache();
        return ApiResult.success();
    }

    /**
     * 获取权限缓存统计
     */
    @Operation(summary = "获取权限缓存统计", description = "获取当前权限缓存的统计信息")
    @GetMapping("/cache/stats")
    @RequirePermission("system:permission:query")
    public ApiResult<String> getCacheStats() {
        String stats = permissionCacheService.getCacheStats();
        return ApiResult.success(stats);
    }
}
