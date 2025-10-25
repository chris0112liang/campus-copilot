package com.smartcampus.edu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.edu.dto.MajorDTO;
import com.smartcampus.edu.service.MajorService;
import com.smartcampus.edu.vo.MajorVO;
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
 * 专业管理Controller
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业管理接口控制器，提供专业的增删改查功能
 */
@RestController
@RequestMapping("/api/majors")
@Tag(name = "专业管理", description = "专业管理相关接口")
@RequiredArgsConstructor
public class MajorController {

    private final MajorService majorService;

    /**
     * 分页查询专业列表
     */
    @GetMapping
    @Operation(summary = "分页查询专业列表", description = "支持按专业名称、院系、状态筛选")
    @RequirePermission("edu:major:query")
    public ApiResult<Page<MajorVO>> getMajorPage(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页记录数") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "专业名称（模糊查询）") @RequestParam(required = false) String majorName,
            @Parameter(description = "院系") @RequestParam(required = false) String faculty,
            @Parameter(description = "状态（1-启用，0-停用）") @RequestParam(required = false) Integer status
    ) {
        Page<MajorVO> result = majorService.getMajorPage(page, size, majorName, faculty, status);
        return ApiResult.success(result);
    }

    /**
     * 查询所有专业列表（不分页）
     */
    @GetMapping("/all")
    @Operation(summary = "查询所有专业列表", description = "不分页，可选择仅查询启用的专业")
    @RequirePermission("edu:major:query")
    public ApiResult<List<MajorVO>> getAllMajors(
            @Parameter(description = "状态（1-启用，0-停用，null-全部）") @RequestParam(required = false) Integer status
    ) {
        List<MajorVO> result = majorService.getAllMajors(status);
        return ApiResult.success(result);
    }

    /**
     * 根据ID查询专业详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询专业详情", description = "根据ID查询专业详细信息")
    @RequirePermission("edu:major:query")
    public ApiResult<MajorVO> getMajorById(
            @Parameter(description = "专业ID") @PathVariable Long id
    ) {
        MajorVO result = majorService.getMajorById(id);
        return ApiResult.success(result);
    }

    /**
     * 创建专业
     */
    @PostMapping
    @Operation(summary = "创建专业", description = "创建新的专业信息")
    @RequirePermission("edu:major:create")
    public ApiResult<Void> createMajor(
            @Valid @RequestBody MajorDTO majorDTO
    ) {
        majorService.createMajor(majorDTO);
        return ApiResult.success();
    }

    /**
     * 更新专业信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新专业信息", description = "根据ID更新专业信息")
    @RequirePermission("edu:major:update")
    public ApiResult<Void> updateMajor(
            @Parameter(description = "专业ID") @PathVariable Long id,
            @Valid @RequestBody MajorDTO majorDTO
    ) {
        majorService.updateMajor(id, majorDTO);
        return ApiResult.success();
    }

    /**
     * 删除专业
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除专业", description = "根据ID删除专业（逻辑删除）")
    @RequirePermission("edu:major:delete")
    public ApiResult<Void> deleteMajor(
            @Parameter(description = "专业ID") @PathVariable Long id
    ) {
        majorService.deleteMajor(id);
        return ApiResult.success();
    }

    /**
     * 批量删除专业
     */
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除专业", description = "根据ID列表批量删除专业")
    @RequirePermission("edu:major:delete")
    public ApiResult<Void> batchDeleteMajors(
            @Parameter(description = "专业ID列表") @RequestBody List<Long> ids
    ) {
        majorService.batchDeleteMajors(ids);
        return ApiResult.success();
    }
}
