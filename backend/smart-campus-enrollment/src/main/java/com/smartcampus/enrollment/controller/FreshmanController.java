package com.smartcampus.enrollment.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.enrollment.dto.FreshmanInfoDTO;
import com.smartcampus.enrollment.service.FreshmanInfoService;
import com.smartcampus.enrollment.vo.FreshmanInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 新生信息管理Controller
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "新生信息管理", description = "新生信息的创建、更新、查询、审核、报到等功能")
@RestController
@RequestMapping("/api/enrollment/freshmen")
@RequiredArgsConstructor
public class FreshmanController {

    private final FreshmanInfoService freshmanInfoService;

    @Operation(summary = "创建新生信息", description = "管理员创建新生信息")
    @PostMapping
    @PreAuthorize("hasAuthority('enrollment:freshman:create')")
    public ApiResult<Long> createFreshman(@Valid @RequestBody FreshmanInfoDTO dto) {
        Long id = freshmanInfoService.createFreshman(dto);
        return ApiResult.success(id);
    }

    @Operation(summary = "更新新生信息", description = "更新新生基本信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('enrollment:freshman:update')")
    public ApiResult<Void> updateFreshman(
            @Parameter(description = "新生ID") @PathVariable Long id,
            @Valid @RequestBody FreshmanInfoDTO dto) {
        freshmanInfoService.updateFreshman(id, dto);
        return ApiResult.success();
    }

    @Operation(summary = "删除新生信息", description = "删除新生信息")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('enrollment:freshman:delete')")
    public ApiResult<Void> deleteFreshman(
            @Parameter(description = "新生ID") @PathVariable Long id) {
        freshmanInfoService.deleteFreshman(id);
        return ApiResult.success();
    }

    @Operation(summary = "获取新生详情", description = "根据ID获取新生详细信息")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('enrollment:freshman:query')")
    public ApiResult<FreshmanInfoVO> getFreshmanInfo(
            @Parameter(description = "新生ID") @PathVariable Long id) {
        FreshmanInfoVO vo = freshmanInfoService.getFreshmanInfo(id);
        return ApiResult.success(vo);
    }

    @Operation(summary = "分页查询新生信息", description = "支持按年份、状态、关键词搜索")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('enrollment:freshman:query')")
    public ApiResult<PageResult<FreshmanInfoVO>> pageFreshmen(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "录取年份") @RequestParam(required = false) Integer admissionYear,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        PageResult<FreshmanInfoVO> result = freshmanInfoService.pageFreshmen(
                page, size, admissionYear, status, keyword);
        return ApiResult.success(result);
    }

    @Operation(summary = "审核新生信息", description = "管理员审核新生提交的信息")
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAuthority('enrollment:freshman:audit')")
    public ApiResult<Void> auditFreshman(
            @Parameter(description = "新生ID") @PathVariable Long id,
            @Parameter(description = "审核人ID") @RequestParam Long auditorId,
            @Parameter(description = "是否通过") @RequestParam Boolean passed,
            @Parameter(description = "审核意见") @RequestParam(required = false) String comment) {
        freshmanInfoService.auditFreshman(id, auditorId, passed, comment);
        return ApiResult.success();
    }

    @Operation(summary = "标记新生已到校", description = "新生到校后标记")
    @PostMapping("/{id}/arrival")
    @PreAuthorize("hasAuthority('enrollment:freshman:arrival')")
    public ApiResult<Void> markAsArrived(
            @Parameter(description = "新生ID") @PathVariable Long id) {
        freshmanInfoService.markAsArrived(id);
        return ApiResult.success();
    }

    @Operation(summary = "标记新生已报到", description = "新生完成报到流程后标记")
    @PostMapping("/{id}/register")
    @PreAuthorize("hasAuthority('enrollment:freshman:register')")
    public ApiResult<Void> markAsRegistered(
            @Parameter(description = "新生ID") @PathVariable Long id) {
        freshmanInfoService.markAsRegistered(id);
        return ApiResult.success();
    }
}
