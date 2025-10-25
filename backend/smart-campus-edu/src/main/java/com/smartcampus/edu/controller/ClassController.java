package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.ClassDTO;
import com.smartcampus.edu.service.ClassService;
import com.smartcampus.edu.vo.ClassVO;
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
 * 班级管理Controller
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级管理接口控制器,提供班级的增删改查功能
 */
@RestController
@RequestMapping("/api/classes")
@Tag(name = "班级管理", description = "班级管理相关接口")
@RequiredArgsConstructor
public class ClassController {

    private final ClassService classService;

    /**
     * 分页查询班级列表
     */
    @GetMapping
    @Operation(summary = "分页查询班级列表", description = "支持按班级名称、专业、年级、状态筛选")
    @RequirePermission("edu:class:query")
    public ApiResult<Page<ClassVO>> getClassPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页记录数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "班级名称（模糊查询）", required = false) @RequestParam(required = false) String className,
            @Parameter(description = "专业ID", required = false) @RequestParam(required = false) Long majorId,
            @Parameter(description = "年级", required = false) @RequestParam(required = false) Integer grade,
            @Parameter(description = "状态（1-启用，0-停用）", required = false) @RequestParam(required = false) Integer status
    ) {
        Page<ClassVO> result = classService.getClassPage(page, size, className, majorId, grade, status);
        return ApiResult.success(result);
    }

    /**
     * 查询所有班级列表（不分页）
     */
    @GetMapping("/all")
    @Operation(summary = "查询所有班级列表", description = "不分页,可选择仅查询启用的班级")
    @RequirePermission("edu:class:query")
    public ApiResult<List<ClassVO>> getAllClasses(
            @Parameter(description = "状态（1-启用，0-停用，null-全部）", required = false) @RequestParam(required = false) Integer status
    ) {
        List<ClassVO> result = classService.getAllClasses(status);
        return ApiResult.success(result);
    }

    /**
     * 根据ID查询班级详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询班级详情", description = "根据ID查询班级详细信息")
    @RequirePermission("edu:class:query")
    public ApiResult<ClassVO> getClassById(
            @Parameter(description = "班级ID") @PathVariable Long id
    ) {
        ClassVO result = classService.getClassById(id);
        return ApiResult.success(result);
    }

    /**
     * 查询指定专业下的所有班级
     */
    @GetMapping("/major/{majorId}")
    @Operation(summary = "查询专业下的班级列表", description = "根据专业ID查询该专业下所有启用的班级")
    @RequirePermission("edu:class:query")
    public ApiResult<List<ClassVO>> getClassesByMajorId(
            @Parameter(description = "专业ID") @PathVariable Long majorId
    ) {
        List<ClassVO> result = classService.getClassesByMajorId(majorId);
        return ApiResult.success(result);
    }

    /**
     * 创建班级
     */
    @PostMapping
    @Operation(summary = "创建班级", description = "创建新的班级信息")
    @RequirePermission("edu:class:create")
    public ApiResult<Void> createClass(
            @Valid @RequestBody ClassDTO classDTO
    ) {
        classService.createClass(classDTO);
        return ApiResult.success();
    }

    /**
     * 更新班级信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新班级信息", description = "根据ID更新班级信息")
    @RequirePermission("edu:class:update")
    public ApiResult<Void> updateClass(
            @Parameter(description = "班级ID") @PathVariable Long id,
            @Valid @RequestBody ClassDTO classDTO
    ) {
        classService.updateClass(id, classDTO);
        return ApiResult.success();
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除班级", description = "根据ID删除班级（逻辑删除）")
    @RequirePermission("edu:class:delete")
    public ApiResult<Void> deleteClass(
            @Parameter(description = "班级ID") @PathVariable Long id
    ) {
        classService.deleteClass(id);
        return ApiResult.success();
    }

    /**
     * 批量删除班级
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除班级", description = "根据ID列表批量删除班级")
    @RequirePermission("edu:class:delete")
    public ApiResult<Void> batchDeleteClasses(
            @Parameter(description = "班级ID列表") @RequestBody List<Long> ids
    ) {
        classService.batchDeleteClasses(ids);
        return ApiResult.success();
    }
}
