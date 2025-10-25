package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.vo.MenuTreeVO;
import com.smartcampus.system.entity.Menu;
import com.smartcampus.system.service.MenuService;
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
 * 菜单管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供菜单管理相关接口，包括菜单树查询、菜单CRUD等功能
 */
@Tag(name = "菜单管理", description = "菜单的增删改查、树形结构查询等接口")
@RestController
@RequestMapping("/api/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    /**
     * 查询菜单树（完整树形结构）
     *
     * @param menuName 菜单名称（模糊查询）
     * @param status 菜单状态
     * @return 菜单树列表
     */
    @Operation(summary = "查询菜单树", description = "查询完整的菜单树形结构，支持按名称和状态筛选")
    @RequirePermission("system:menu:query")
    @GetMapping("/tree")
    public ApiResult<List<Menu>> listMenuTree(
            @Parameter(description = "菜单名称") @RequestParam(required = false) String menuName,
            @Parameter(description = "菜单状态") @RequestParam(required = false) Integer status
    ) {
        List<Menu> menuTree = menuService.listMenuTree(menuName, status);
        return ApiResult.success(menuTree);
    }

    /**
     * 查询所有菜单列表（扁平结构）
     *
     * @return 菜单列表
     */
    @Operation(summary = "查询所有菜单", description = "查询所有菜单的扁平列表")
    @RequirePermission("system:menu:query")
    @GetMapping
    public ApiResult<List<Menu>> listAllMenus() {
        List<Menu> menus = menuService.listAllMenus();
        return ApiResult.success(menus);
    }

    /**
     * 根据用户ID查询用户菜单树（完整信息）
     *
     * @param userId 用户ID
     * @return 用户菜单树
     */
    @Operation(summary = "查询用户菜单树", description = "根据用户权限返回可见的菜单树（完整信息）")
    @RequirePermission("system:menu:query")
    @GetMapping("/user/{userId}")
    public ApiResult<List<Menu>> listMenuTreeByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId
    ) {
        List<Menu> menuTree = menuService.listMenuTreeByUserId(userId);
        return ApiResult.success(menuTree);
    }

    /**
     * 根据用户ID查询用户菜单树（前端路由格式）
     *
     * @param userId 用户ID
     * @return 用户菜单树（前端路由格式）
     */
    @Operation(summary = "查询用户路由菜单", description = "根据用户权限返回前端路由格式的菜单树")
    @RequirePermission("system:menu:query")
    @GetMapping("/user/{userId}/routes")
    public ApiResult<List<MenuTreeVO>> getMenuRoutesByUserId(
            @Parameter(description = "用户ID") @PathVariable Long userId
    ) {
        List<MenuTreeVO> menuRoutes = menuService.getMenuTreeByUserId(userId);
        return ApiResult.success(menuRoutes);
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    @Operation(summary = "查询菜单详情", description = "根据菜单ID查询详细信息")
    @RequirePermission("system:menu:query")
    @GetMapping("/{id}")
    public ApiResult<Menu> getMenuById(
            @Parameter(description = "菜单ID") @PathVariable Long id
    ) {
        Menu menu = menuService.getMenuById(id);
        return ApiResult.success(menu);
    }

    /**
     * 创建菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @OperationLog(module = "菜单管理", type = "INSERT", description = "创建菜单")
    @Operation(summary = "创建菜单", description = "新增菜单或按钮")
    @RequirePermission("system:menu:create")
    @PostMapping
    public ApiResult<Boolean> createMenu(@Valid @RequestBody Menu menu) {
        Boolean result = menuService.createMenu(menu);
        return ApiResult.success(result);
    }

    /**
     * 更新菜单
     *
     * @param id 菜单ID
     * @param menu 菜单信息
     * @return 操作结果
     */
    @OperationLog(module = "菜单管理", type = "UPDATE", description = "更新菜单")
    @Operation(summary = "更新菜单", description = "修改菜单信息")
    @RequirePermission("system:menu:update")
    @PutMapping("/{id}")
    public ApiResult<Boolean> updateMenu(
            @Parameter(description = "菜单ID") @PathVariable Long id,
            @Valid @RequestBody Menu menu
    ) {
        menu.setId(id);
        Boolean result = menuService.updateMenu(menu);
        return ApiResult.success(result);
    }

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @OperationLog(module = "菜单管理", type = "DELETE", description = "删除菜单")
    @Operation(summary = "删除菜单", description = "逻辑删除菜单（如有子菜单则不允许删除）")
    @RequirePermission("system:menu:delete")
    @DeleteMapping("/{id}")
    public ApiResult<Boolean> deleteMenu(
            @Parameter(description = "菜单ID") @PathVariable Long id
    ) {
        Boolean result = menuService.deleteMenu(id);
        return ApiResult.success(result);
    }
}
