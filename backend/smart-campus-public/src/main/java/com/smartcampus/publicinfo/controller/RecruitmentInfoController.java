package com.smartcampus.publicinfo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.publicinfo.dto.RecruitmentInfoQueryDTO;
import com.smartcampus.publicinfo.service.RecruitmentInfoService;
import com.smartcampus.publicinfo.vo.RecruitmentInfoVO;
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
 * 招生信息Controller（无需登录）
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/public/recruitment")
@RequiredArgsConstructor
@Tag(name = "招生信息管理", description = "官网招生信息接口（无需登录）")
public class RecruitmentInfoController {

    private final RecruitmentInfoService recruitmentInfoService;

    @GetMapping("/page")
    @Operation(summary = "分页查询招生信息", description = "无需登录，支持多条件查询")
    public ApiResult<Page<RecruitmentInfoVO>> page(RecruitmentInfoQueryDTO dto) {
        return ApiResult.success(recruitmentInfoService.pagePublic(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询招生信息详情", description = "无需登录，自动增加浏览次数")
    public ApiResult<RecruitmentInfoVO> getById(
            @Parameter(description = "信息ID", required = true) 
            @PathVariable Long id) {
        recruitmentInfoService.incrementViews(id);
        return ApiResult.success(recruitmentInfoService.getPublicById(id));
    }

    @GetMapping("/latest")
    @Operation(summary = "查询最新招生信息", description = "无需登录")
    public ApiResult<List<RecruitmentInfoVO>> listLatest(
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(recruitmentInfoService.listLatest(limit));
    }

    @GetMapping("/top")
    @Operation(summary = "查询置顶招生信息", description = "无需登录")
    public ApiResult<List<RecruitmentInfoVO>> listTop() {
        return ApiResult.success(recruitmentInfoService.listTop());
    }

    @GetMapping("/years")
    @Operation(summary = "查询可用年份列表", description = "无需登录，用于年份筛选")
    public ApiResult<List<Integer>> listAvailableYears() {
        return ApiResult.success(recruitmentInfoService.listAvailableYears());
    }

    @GetMapping("/year/{year}")
    @Operation(summary = "按年份查询招生信息", description = "无需登录")
    public ApiResult<List<RecruitmentInfoVO>> listByYear(
            @Parameter(description = "年份", required = true, example = "2025") 
            @PathVariable Integer year) {
        return ApiResult.success(recruitmentInfoService.listByYear(year));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "按类别查询招生信息", description = "无需登录")
    public ApiResult<List<RecruitmentInfoVO>> listByCategory(
            @Parameter(description = "类别: 招生计划/招生章程/录取结果/咨询渠道", required = true) 
            @PathVariable String category,
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(recruitmentInfoService.listByCategory(category, limit));
    }
}
