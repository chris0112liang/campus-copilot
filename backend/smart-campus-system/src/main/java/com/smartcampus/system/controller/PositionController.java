package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PositionDTO;
import com.smartcampus.system.service.PositionService;
import com.smartcampus.system.vo.PositionVO;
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
 * 岗位控制器
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 岗位管理的增删改查、岗位-角色关联、岗位-用户关联功能
 */
@Tag(name = "岗位管理", description = "岗位的增删改查、岗位-角色关联、岗位-用户关联管理功能")
@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
@Validated
public class PositionController {

    private final PositionService positionService;

    // ========== 基本CRUD操作 ==========

    /**
     * 分页查询岗位
     */
    @Operation(summary = "分页查询岗位", description = "分页查询岗位列表，支持多条件筛选")
    @GetMapping
    @RequirePermission("system:position:query")
    public ApiResult<PageResult<PositionVO>> getPositionPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "岗位名称") @RequestParam(required = false) String name,
            @Parameter(description = "部门ID") @RequestParam(required = false) Long departmentId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        PageResult<PositionVO> result = positionService.getPositionPage(
                page, size, name, departmentId, status);
        return ApiResult.success(result);
    }

    /**
     * 获取岗位详情
     */
    @Operation(summary = "获取岗位详情", description = "根据ID获取岗位的详细信息")
    @GetMapping("/{id}")
    @RequirePermission("system:position:query")
    public ApiResult<PositionVO> getPosition(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        PositionVO position = positionService.getPosition(id);
        return ApiResult.success(position);
    }

    /**
     * 创建岗位
     */
    @Operation(summary = "创建岗位", description = "创建新的岗位")
    @PostMapping
    @RequirePermission("system:position:create")
    @OperationLog(module = "岗位管理", description = "创建岗位", type = "CREATE")
    public ApiResult<Long> createPosition(@Valid @RequestBody PositionDTO dto) {
        Long id = positionService.createPosition(dto);
        return ApiResult.success(id);
    }

    /**
     * 更新岗位
     */
    @Operation(summary = "更新岗位", description = "更新岗位信息")
    @PutMapping("/{id}")
    @RequirePermission("system:position:update")
    @OperationLog(module = "岗位管理", description = "更新岗位", type = "UPDATE")
    public ApiResult<Void> updatePosition(
            @Parameter(description = "岗位ID") @PathVariable Long id,
            @Valid @RequestBody PositionDTO dto) {
        dto.setId(id);
        positionService.updatePosition(dto);
        return ApiResult.success();
    }

    /**
     * 删除岗位
     */
    @Operation(summary = "删除岗位", description = "删除岗位（逻辑删除）")
    @DeleteMapping("/{id}")
    @RequirePermission("system:position:delete")
    @OperationLog(module = "岗位管理", description = "删除岗位", type = "DELETE")
    public ApiResult<Void> deletePosition(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        positionService.deletePosition(id);
        return ApiResult.success();
    }

    // ========== 启用/禁用操作 ==========

    /**
     * 启用岗位
     */
    @Operation(summary = "启用岗位", description = "启用指定岗位")
    @PostMapping("/{id}/enable")
    @RequirePermission("system:position:update")
    @OperationLog(module = "岗位管理", description = "启用岗位", type = "UPDATE")
    public ApiResult<Void> enablePosition(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        positionService.enablePosition(id);
        return ApiResult.success();
    }

    /**
     * 禁用岗位
     */
    @Operation(summary = "禁用岗位", description = "禁用指定岗位")
    @PostMapping("/{id}/disable")
    @RequirePermission("system:position:update")
    @OperationLog(module = "岗位管理", description = "禁用岗位", type = "UPDATE")
    public ApiResult<Void> disablePosition(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        positionService.disablePosition(id);
        return ApiResult.success();
    }

    // ========== 岗位-角色关联管理 ==========

    /**
     * 分配角色到岗位
     */
    @Operation(summary = "分配角色到岗位", description = "批量分配角色到指定岗位")
    @PostMapping("/{id}/roles")
    @RequirePermission("system:position:assign")
    @OperationLog(module = "岗位管理", description = "分配角色到岗位", type = "UPDATE")
    public ApiResult<Void> assignRolesToPosition(
            @Parameter(description = "岗位ID") @PathVariable Long id,
            @RequestBody List<Long> roleIds) {
        positionService.assignRolesToPosition(id, roleIds);
        return ApiResult.success();
    }

    /**
     * 查询岗位的角色
     */
    @Operation(summary = "查询岗位的角色", description = "查询指定岗位关联的所有角色ID")
    @GetMapping("/{id}/roles")
    @RequirePermission("system:position:query")
    public ApiResult<List<Long>> getPositionRoles(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        List<Long> roleIds = positionService.getPositionRoleIds(id);
        return ApiResult.success(roleIds);
    }

    /**
     * 移除岗位的角色
     */
    @Operation(summary = "移除岗位的角色", description = "移除岗位的指定角色")
    @DeleteMapping("/{positionId}/roles/{roleId}")
    @RequirePermission("system:position:assign")
    @OperationLog(module = "岗位管理", description = "移除岗位的角色", type = "DELETE")
    public ApiResult<Void> removeRoleFromPosition(
            @Parameter(description = "岗位ID") @PathVariable Long positionId,
            @Parameter(description = "角色ID") @PathVariable Long roleId) {
        positionService.removeRoleFromPosition(positionId, roleId);
        return ApiResult.success();
    }

    // ========== 岗位-用户关联管理 ==========

    /**
     * 分配用户到岗位
     */
    @Operation(summary = "分配用户到岗位", description = "批量分配用户到指定岗位")
    @PostMapping("/{id}/users")
    @RequirePermission("system:position:assign")
    @OperationLog(module = "岗位管理", description = "分配用户到岗位", type = "UPDATE")
    public ApiResult<Void> assignUsersToPosition(
            @Parameter(description = "岗位ID") @PathVariable Long id,
            @RequestBody List<Long> userIds) {
        positionService.batchAssignUsersToPosition(id, userIds);
        return ApiResult.success();
    }

    /**
     * 查询岗位的用户
     */
    @Operation(summary = "查询岗位的用户", description = "查询指定岗位关联的所有用户ID")
    @GetMapping("/{id}/users")
    @RequirePermission("system:position:query")
    public ApiResult<List<Long>> getPositionUsers(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        List<Long> userIds = positionService.getPositionUserIds(id);
        return ApiResult.success(userIds);
    }

    /**
     * 移除岗位的用户
     */
    @Operation(summary = "移除岗位的用户", description = "移除岗位的指定用户")
    @DeleteMapping("/{positionId}/users/{userId}")
    @RequirePermission("system:position:assign")
    @OperationLog(module = "岗位管理", description = "移除岗位的用户", type = "DELETE")
    public ApiResult<Void> removeUserFromPosition(
            @Parameter(description = "岗位ID") @PathVariable Long positionId,
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        positionService.removeUserFromPosition(positionId, userId);
        return ApiResult.success();
    }

    // ========== 综合查询 ==========

    /**
     * 查询部门的岗位
     */
    @Operation(summary = "查询部门的岗位", description = "查询指定部门的所有岗位")
    @GetMapping("/department/{departmentId}")
    @RequirePermission("system:position:query")
    public ApiResult<List<PositionVO>> getDepartmentPositions(
            @Parameter(description = "部门ID") @PathVariable Long departmentId) {
        List<PositionVO> positions = positionService.getDepartmentPositions(departmentId);
        return ApiResult.success(positions);
    }

    /**
     * 查询岗位的用户数量
     */
    @Operation(summary = "查询岗位的用户数量", description = "统计指定岗位的用户数量")
    @GetMapping("/{id}/user-count")
    @RequirePermission("system:position:query")
    public ApiResult<Long> getPositionUserCount(
            @Parameter(description = "岗位ID") @PathVariable Long id) {
        Long count = positionService.getPositionUserCount(id);
        return ApiResult.success(count);
    }

    /**
     * 查询用户的岗位
     */
    @Operation(summary = "查询用户的岗位", description = "查询指定用户的所有岗位")
    @GetMapping("/user/{userId}")
    @RequirePermission("system:position:query")
    public ApiResult<List<PositionVO>> getUserPositions(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        List<PositionVO> positions = positionService.getUserPositions(userId);
        return ApiResult.success(positions);
    }
}
