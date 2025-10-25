package com.smartcampus.system.controller;

import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.DepartmentDTO;
import com.smartcampus.system.service.DepartmentService;
import com.smartcampus.system.vo.DepartmentTreeNodeVO;
import com.smartcampus.system.vo.DepartmentVO;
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
 * 部门控制器
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门组织架构管理，包括部门的增删改查、树形结构管理
 */
@Tag(name = "部门管理", description = "部门组织架构的增删改查、树形结构管理功能")
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
@Validated
public class DepartmentController {

    private final DepartmentService departmentService;

    /**
     * 创建部门
     */
    @Operation(summary = "创建部门", description = "创建新的部门，支持设置父部门构建树形结构")
    @PostMapping
    @RequirePermission("system:department:create")
    @OperationLog(module = "部门管理", description = "创建部门", type = "CREATE")
    public ApiResult<Long> createDepartment(@Valid @RequestBody DepartmentDTO dto) {
        Long id = departmentService.createDepartment(dto);
        return ApiResult.success(id);
    }

    /**
     * 更新部门
     */
    @Operation(summary = "更新部门", description = "更新部门信息")
    @PutMapping("/{id}")
    @RequirePermission("system:department:update")
    @OperationLog(module = "部门管理", description = "更新部门", type = "UPDATE")
    public ApiResult<Void> updateDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO dto) {
        departmentService.updateDepartment(id, dto);
        return ApiResult.success();
    }

    /**
     * 删除部门
     */
    @Operation(summary = "删除部门", description = "删除部门，检查是否有子部门和关联用户")
    @DeleteMapping("/{id}")
    @RequirePermission("system:department:delete")
    @OperationLog(module = "部门管理", description = "删除部门", type = "DELETE")
    public ApiResult<Void> deleteDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ApiResult.success();
    }

    /**
     * 获取部门详情
     */
    @Operation(summary = "获取部门详情", description = "获取部门的详细信息")
    @GetMapping("/{id}")
    @RequirePermission("system:department:query")
    public ApiResult<DepartmentVO> getDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        DepartmentVO department = departmentService.getDepartment(id);
        return ApiResult.success(department);
    }

    /**
     * 分页查询部门
     */
    @Operation(summary = "分页查询部门", description = "分页查询部门列表，支持多条件筛选")
    @GetMapping("/page")
    @RequirePermission("system:department:query")
    public ApiResult<PageResult<DepartmentVO>> getDepartmentPage(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "部门名称") @RequestParam(required = false) String name,
            @Parameter(description = "部门编码") @RequestParam(required = false) String code,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        PageResult<DepartmentVO> result = departmentService.getDepartmentPage(
                current, size, name, code, status);
        return ApiResult.success(result);
    }

    /**
     * 获取部门树形结构
     */
    @Operation(summary = "获取部门树", description = "获取完整的部门树形结构")
    @GetMapping("/tree")
    @RequirePermission("system:department:query")
    public ApiResult<List<DepartmentTreeNodeVO>> getDepartmentTree() {
        List<DepartmentTreeNodeVO> tree = departmentService.getDepartmentTree();
        return ApiResult.success(tree);
    }

    /**
     * 获取部门子节点
     */
    @Operation(summary = "获取子部门", description = "获取指定部门的所有子部门")
    @GetMapping("/{parentId}/children")
    @RequirePermission("system:department:query")
    public ApiResult<List<DepartmentVO>> getChildren(
            @Parameter(description = "父部门ID") @PathVariable Long parentId) {
        List<DepartmentVO> children = departmentService.getChildren(parentId);
        return ApiResult.success(children);
    }

    /**
     * 移动部门节点
     */
    @Operation(summary = "移动部门", description = "移动部门到新的父部门下")
    @PostMapping("/{id}/move")
    @RequirePermission("system:department:update")
    @OperationLog(module = "部门管理", description = "移动部门", type = "UPDATE")
    public ApiResult<Void> moveDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id,
            @Parameter(description = "新父部门ID，0表示根节点") @RequestParam Long newParentId) {
        departmentService.moveDepartment(id, newParentId);
        return ApiResult.success();
    }

    /**
     * 启用部门
     */
    @Operation(summary = "启用部门", description = "启用指定部门")
    @PostMapping("/{id}/enable")
    @RequirePermission("system:department:update")
    @OperationLog(module = "部门管理", description = "启用部门", type = "UPDATE")
    public ApiResult<Void> enableDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        departmentService.enableDepartment(id);
        return ApiResult.success();
    }

    /**
     * 禁用部门
     */
    @Operation(summary = "禁用部门", description = "禁用指定部门")
    @PostMapping("/{id}/disable")
    @RequirePermission("system:department:update")
    @OperationLog(module = "部门管理", description = "禁用部门", type = "UPDATE")
    public ApiResult<Void> disableDepartment(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        departmentService.disableDepartment(id);
        return ApiResult.success();
    }

    /**
     * 获取部门用户统计
     */
    @Operation(summary = "部门用户统计", description = "统计各部门的用户数量")
    @GetMapping("/user-count")
    @RequirePermission("system:department:query")
    public ApiResult<Object> getDepartmentUserCount() {
        Object statistics = departmentService.getDepartmentUserCount();
        return ApiResult.success(statistics);
    }

    /**
     * 搜索部门
     */
    @Operation(summary = "搜索部门", description = "根据关键词搜索部门")
    @GetMapping("/search")
    @RequirePermission("system:department:query")
    public ApiResult<List<DepartmentVO>> searchDepartments(
            @Parameter(description = "搜索关键词") @RequestParam String keyword) {
        List<DepartmentVO> results = departmentService.searchDepartments(keyword);
        return ApiResult.success(results);
    }

    /**
     * 获取所有部门（下拉框用）
     */
    @Operation(summary = "获取所有部门", description = "获取所有启用的部门，用于下拉框选择")
    @GetMapping("/all")
    @RequirePermission("system:department:query")
    public ApiResult<List<DepartmentVO>> getAllDepartments() {
        List<DepartmentVO> departments = departmentService.getAllEnabledDepartments();
        return ApiResult.success(departments);
    }
}