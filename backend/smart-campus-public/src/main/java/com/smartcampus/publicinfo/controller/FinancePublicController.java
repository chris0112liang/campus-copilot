package com.smartcampus.publicinfo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.publicinfo.dto.FinancePublicQueryDTO;
import com.smartcampus.publicinfo.service.FinancePublicService;
import com.smartcampus.publicinfo.vo.FinancePublicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 财务公开Controller（无需登录）
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/public/finance")
@RequiredArgsConstructor
@Tag(name = "财务公开管理", description = "官网财务公开接口（无需登录）")
public class FinancePublicController {

    private final FinancePublicService financePublicService;

    @GetMapping("/page")
    @Operation(summary = "分页查询财务公开信息", description = "无需登录，支持多条件查询")
    public ApiResult<Page<FinancePublicVO>> page(FinancePublicQueryDTO dto) {
        return ApiResult.success(financePublicService.pagePublic(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询财务公开详情", description = "无需登录，自动增加浏览次数")
    public ApiResult<FinancePublicVO> getById(
            @Parameter(description = "信息ID", required = true) 
            @PathVariable Long id) {
        financePublicService.incrementViews(id);
        return ApiResult.success(financePublicService.getPublicById(id));
    }

    @GetMapping("/latest")
    @Operation(summary = "查询最新财务信息", description = "无需登录")
    public ApiResult<List<FinancePublicVO>> listLatest(
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(financePublicService.listLatest(limit));
    }

    @GetMapping("/top")
    @Operation(summary = "查询置顶财务信息", description = "无需登录")
    public ApiResult<List<FinancePublicVO>> listTop() {
        return ApiResult.success(financePublicService.listTop());
    }

    @GetMapping("/years")
    @Operation(summary = "查询可用年度列表", description = "无需登录，用于年度筛选")
    public ApiResult<List<Integer>> listAvailableYears() {
        return ApiResult.success(financePublicService.listAvailableYears());
    }

    @GetMapping("/year/{year}")
    @Operation(summary = "按年度查询财务信息", description = "无需登录")
    public ApiResult<List<FinancePublicVO>> listByYear(
            @Parameter(description = "年度", required = true, example = "2024") 
            @PathVariable Integer year) {
        return ApiResult.success(financePublicService.listByYear(year));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "按类型查询财务信息", description = "无需登录")
    public ApiResult<List<FinancePublicVO>> listByType(
            @Parameter(description = "类型: 预算公开/决算公开/收费标准/其他", required = true) 
            @PathVariable String type,
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(financePublicService.listByType(type, limit));
    }
}
