package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.UserGroupDTO;
import com.smartcampus.system.service.UserGroupService;
import com.smartcampus.system.vo.UserGroupVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 用户组控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户组管理的增删改查、用户组-用户关联、用户组-角色关联、自动授权功能
 */
@Tag(name = "用户组管理", description = "用户组的增删改查、批量授权、自动授权管理功能")
@RestController
@RequestMapping("/api/user-groups")
@RequiredArgsConstructor
@Validated
public class UserGroupController {

    private final UserGroupService userGroupService;

    // ========== 基本CRUD操作 ==========

    /**
     * 分页查询用户组
     */
    @Operation(summary = "分页查询用户组", description = "分页查询用户组列表，支持多条件筛选")
    @GetMapping
    @RequirePermission("system:userGroup:query")
    public ApiResult<PageResult<UserGroupVO>> getUserGroupPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户组名称") @RequestParam(required = false) String groupName,
            @Parameter(description = "用户组类型") @RequestParam(required = false) String groupType,
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        PageResult<UserGroupVO> result = userGroupService.getUserGroupPage(
                page, size, groupName, groupType, departmentId, status);
        return ApiResult.success(result);
    }

    /**
     * 获取用户组详情
     */
    @Operation(summary = "获取用户组详情", description = "根据ID获取用户组的详细信息")
    @GetMapping("/{id}")
    @RequirePermission("system:userGroup:query")
    public ApiResult<UserGroupVO> getUserGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        UserGroupVO userGroup = userGroupService.getUserGroup(id);
        return ApiResult.success(userGroup);
    }

    /**
     * 创建用户组
     */
    @Operation(summary = "创建用户组", description = "创建新的用户组")
    @PostMapping
    @RequirePermission("system:userGroup:create")
    @OperationLog(module = "用户组管理", description = "创建用户组", type = "CREATE")
    public ApiResult<Long> createUserGroup(@Valid @RequestBody UserGroupDTO dto) {
        Long id = userGroupService.createUserGroup(dto);
        return ApiResult.success(id);
    }

    /**
     * 更新用户组
     */
    @Operation(summary = "更新用户组", description = "更新用户组信息")
    @PutMapping("/{id}")
    @RequirePermission("system:userGroup:update")
    @OperationLog(module = "用户组管理", description = "更新用户组", type = "UPDATE")
    public ApiResult<Void> updateUserGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id,
            @Valid @RequestBody UserGroupDTO dto) {
        dto.setId(id);
        userGroupService.updateUserGroup(dto);
        return ApiResult.success();
    }

    /**
     * 删除用户组
     */
    @Operation(summary = "删除用户组", description = "删除用户组（逻辑删除）")
    @DeleteMapping("/{id}")
    @RequirePermission("system:userGroup:delete")
    @OperationLog(module = "用户组管理", description = "删除用户组", type = "DELETE")
    public ApiResult<Void> deleteUserGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.deleteUserGroup(id);
        return ApiResult.success();
    }

    // ========== 启用/禁用操作 ==========

    /**
     * 启用用户组
     */
    @Operation(summary = "启用用户组", description = "启用指定用户组")
    @PostMapping("/{id}/enable")
    @RequirePermission("system:userGroup:update")
    @OperationLog(module = "用户组管理", description = "启用用户组", type = "UPDATE")
    public ApiResult<Void> enableUserGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.enableUserGroup(id);
        return ApiResult.success();
    }

    /**
     * 禁用用户组
     */
    @Operation(summary = "禁用用户组", description = "禁用指定用户组")
    @PostMapping("/{id}/disable")
    @RequirePermission("system:userGroup:update")
    @OperationLog(module = "用户组管理", description = "禁用用户组", type = "UPDATE")
    public ApiResult<Void> disableUserGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.disableUserGroup(id);
        return ApiResult.success();
    }

    // ========== 用户组-用户关联管理 ==========

    /**
     * 批量添加用户到用户组
     */
    @Operation(summary = "批量添加用户到用户组", description = "批量添加用户到指定用户组，自动授权组的角色")
    @PostMapping("/{id}/users")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "批量添加用户到用户组", type = "UPDATE")
    public ApiResult<Void> addUsersToGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id,
            @RequestBody List<Long> userIds) {
        userGroupService.batchAddUsersToGroup(id, userIds);
        return ApiResult.success();
    }

    /**
     * 查询用户组的用户
     */
    @Operation(summary = "查询用户组的用户", description = "查询指定用户组的所有用户ID")
    @GetMapping("/{id}/users")
    @RequirePermission("system:userGroup:query")
    public ApiResult<List<Long>> getGroupUsers(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        List<Long> userIds = userGroupService.getGroupUserIds(id);
        return ApiResult.success(userIds);
    }

    /**
     * 从用户组移除用户
     */
    @Operation(summary = "从用户组移除用户", description = "从用户组移除指定用户，自动取消授权")
    @DeleteMapping("/{groupId}/users/{userId}")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "从用户组移除用户", type = "DELETE")
    public ApiResult<Void> removeUserFromGroup(
            @Parameter(description = "用户组ID") @PathVariable Long groupId,
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        userGroupService.removeUserFromGroup(groupId, userId);
        return ApiResult.success();
    }

    /**
     * 清空用户组的所有用户
     */
    @Operation(summary = "清空用户组的所有用户", description = "清空用户组的所有用户，取消所有用户的授权")
    @DeleteMapping("/{id}/users")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "清空用户组的所有用户", type = "DELETE")
    public ApiResult<Void> clearGroupUsers(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.clearGroupUsers(id);
        return ApiResult.success();
    }

    // ========== 用户组-角色关联管理 ==========

    /**
     * 分配角色到用户组
     */
    @Operation(summary = "分配角色到用户组", description = "批量分配角色到指定用户组，组内所有用户自动获得这些角色")
    @PostMapping("/{id}/roles")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "分配角色到用户组", type = "UPDATE")
    public ApiResult<Void> assignRolesToGroup(
            @Parameter(description = "用户组ID") @PathVariable Long id,
            @RequestBody List<Long> roleIds) {
        userGroupService.assignRolesToGroup(id, roleIds);
        return ApiResult.success();
    }

    /**
     * 查询用户组的角色
     */
    @Operation(summary = "查询用户组的角色", description = "查询指定用户组关联的所有角色ID")
    @GetMapping("/{id}/roles")
    @RequirePermission("system:userGroup:query")
    public ApiResult<List<Long>> getGroupRoles(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        List<Long> roleIds = userGroupService.getGroupRoleIds(id);
        return ApiResult.success(roleIds);
    }

    /**
     * 从用户组移除角色
     */
    @Operation(summary = "从用户组移除角色", description = "从用户组移除指定角色，并取消组内用户的该角色")
    @DeleteMapping("/{groupId}/roles/{roleId}")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "从用户组移除角色", type = "DELETE")
    public ApiResult<Void> removeRoleFromGroup(
            @Parameter(description = "用户组ID") @PathVariable Long groupId,
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        userGroupService.removeRoleFromGroup(groupId, roleId);
        return ApiResult.success();
    }

    /**
     * 清空用户组的所有角色
     */
    @Operation(summary = "清空用户组的所有角色", description = "清空用户组的所有角色，取消组内用户的所有组角色")
    @DeleteMapping("/{id}/roles")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "清空用户组的所有角色", type = "DELETE")
    public ApiResult<Void> clearGroupRoles(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.clearGroupRoles(id);
        return ApiResult.success();
    }

    // ========== 自动授权操作 ==========

    /**
     * 同步用户组角色到用户
     */
    @Operation(summary = "同步用户组角色到用户", description = "将用户组的所有角色分配给组内所有用户")
    @PostMapping("/{id}/sync-roles")
    @RequirePermission("system:userGroup:assign")
    @OperationLog(module = "用户组管理", description = "同步用户组角色到用户", type = "UPDATE")
    public ApiResult<Void> syncGroupRoles(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        userGroupService.syncGroupRolesToUsers(id);
        return ApiResult.success();
    }

    // ========== 综合查询 ==========

    /**
     * 查询用户的用户组
     */
    @Operation(summary = "查询用户的用户组", description = "查询指定用户所属的所有用户组")
    @GetMapping("/user/{userId}")
    @RequirePermission("system:userGroup:query")
    public ApiResult<List<UserGroupVO>> getUserGroups(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<UserGroupVO> userGroups = userGroupService.getUserGroups(userId);
        return ApiResult.success(userGroups);
    }

    /**
     * 查询用户组的用户数量
     */
    @Operation(summary = "查询用户组的用户数量", description = "统计指定用户组的用户数量")
    @GetMapping("/{id}/user-count")
    @RequirePermission("system:userGroup:query")
    public ApiResult<Long> countGroupUsers(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        Long count = userGroupService.countGroupUsers(id);
        return ApiResult.success(count);
    }

    /**
     * 查询用户组的角色数量
     */
    @Operation(summary = "查询用户组的角色数量", description = "统计指定用户组的角色数量")
    @GetMapping("/{id}/role-count")
    @RequirePermission("system:userGroup:query")
    public ApiResult<Long> countGroupRoles(
            @Parameter(description = "用户组ID") @PathVariable Long id) {
        Long count = userGroupService.countGroupRoles(id);
        return ApiResult.success(count);
    }

    /**
     * 获取所有启用的用户组
     */
    @Operation(summary = "获取所有启用的用户组", description = "获取所有启用的用户组，用于下拉框选择")
    @GetMapping("/all")
    @RequirePermission("system:userGroup:query")
    public ApiResult<List<UserGroupVO>> getAllEnabledUserGroups() {
        List<UserGroupVO> userGroups = userGroupService.getAllEnabledUserGroups();
        return ApiResult.success(userGroups);
    }
}
