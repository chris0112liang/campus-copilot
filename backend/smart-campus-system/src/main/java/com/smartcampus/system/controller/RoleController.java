package com.smartcampus.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.system.entity.Role;
import com.smartcampus.system.service.RoleMenuService;
import com.smartcampus.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
 * 角色管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供角色管理相关接口，包括角色CRUD、权限分配等功能
 */
@Tag(name = "角色管理", description = "角色的增删改查、权限分配等接口")
@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;
    private final RoleMenuService roleMenuService;

    /**
     * 分页查询角色列表
     *
     * @param current 当前页码
     * @param size 每页条数
     * @param roleName 角色名称（模糊查询）
     * @param roleKey 角色标识（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @Operation(summary = "分页查询角色列表", description = "支持角色名称、角色标识、状态的条件查询")
    @RequirePermission("system:role:query")
    @GetMapping
    public ApiResult<Page<Role>> listRoles(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "角色名称") @RequestParam(required = false) String roleName,
            @Parameter(description = "角色标识") @RequestParam(required = false) String roleKey,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status
    ) {
        Page<Role> page = roleService.listRoles(current, size, roleName, roleKey, status);
        return ApiResult.success(page);
    }

    /**
     * 查询所有角色列表（用于下拉选择）
     *
     * @return 角色列表
     */
    @Operation(summary = "查询所有角色", description = "查询所有启用的角色（用于下拉选择）")
    @RequirePermission("system:role:query")
    @GetMapping("/all")
    public ApiResult<List<Role>> listAllRoles() {
        List<Role> roles = roleService.listAllRoles();
        return ApiResult.success(roles);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息
     */
    @Operation(summary = "查询角色详情", description = "根据角色ID查询详细信息")
    @RequirePermission("system:role:query")
    @GetMapping("/{id}")
    public ApiResult<Role> getRoleById(
            @Parameter(description = "角色ID") @PathVariable Long id
    ) {
        Role role = roleService.getRoleById(id);
        return ApiResult.success(role);
    }

    /**
     * 创建角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @OperationLog(module = "角色管理", type = "INSERT", description = "创建角色")
    @Operation(summary = "创建角色", description = "新增角色")
    @RequirePermission("system:role:create")
    @PostMapping
    public ApiResult<Boolean> createRole(@Valid @RequestBody Role role) {
        Boolean result = roleService.createRole(role);
        return ApiResult.success(result);
    }

    /**
     * 更新角色
     *
     * @param id 角色ID
     * @param role 角色信息
     * @return 操作结果
     */
    @OperationLog(module = "角色管理", type = "UPDATE", description = "更新角色信息")
    @Operation(summary = "更新角色", description = "修改角色信息")
    @RequirePermission("system:role:update")
    @PutMapping("/{id}")
    public ApiResult<Boolean> updateRole(
            @Parameter(description = "角色ID") @PathVariable Long id,
            @Valid @RequestBody Role role
    ) {
        role.setId(id);
        Boolean result = roleService.updateRole(role);
        return ApiResult.success(result);
    }

    /**
     * 删除角色
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @OperationLog(module = "角色管理", type = "DELETE", description = "删除角色")
    @Operation(summary = "删除角色", description = "逻辑删除角色（如有用户关联则不允许删除）")
    @RequirePermission("system:role:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Boolean> deleteRole(
            @Parameter(description = "角色ID") @PathVariable Long id
    ) {
        Boolean result = roleService.deleteRole(id);
        return ApiResult.success(result);
    }

    /**
     * 批量删除角色
     *
     * @param ids 角色ID列表
     * @return 操作结果
     */
    @OperationLog(module = "角色管理", type = "DELETE", description = "批量删除角色")
    @Operation(summary = "批量删除角色", description = "批量逻辑删除角色")
    @RequirePermission("system:role:delete")
    @DeleteMapping("/batch")
    public ApiResult<Boolean> batchDeleteRoles(@RequestBody List<Long> ids) {
        Boolean result = roleService.batchDeleteRoles(ids);
        return ApiResult.success(result);
    }

    /**
     * 为角色分配菜单权限
     *
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 操作结果
     */
    @OperationLog(module = "角色管理", type = "UPDATE", description = "分配角色菜单权限")
    @Operation(summary = "分配角色权限", description = "为角色分配菜单权限")
    @RequirePermission("system:role:assign")
    @PutMapping("/{roleId}/menus")
    public ApiResult<Boolean> assignMenusToRole(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @RequestBody List<Long> menuIds
    ) {
        Boolean result = roleMenuService.assignMenusToRole(roleId, menuIds);
        return ApiResult.success(result);
    }

    /**
     * 查询角色拥有的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @Operation(summary = "查询角色权限", description = "查询角色拥有的菜单ID列表")
    @RequirePermission("system:role:query")
    @GetMapping("/{roleId}/menus")
    public ApiResult<List<Long>> listMenuIdsByRoleId(
            @Parameter(description = "角色ID") @PathVariable Long roleId
    ) {
        List<Long> menuIds = roleMenuService.listMenuIdsByRoleId(roleId);
        return ApiResult.success(menuIds);
    }
}
