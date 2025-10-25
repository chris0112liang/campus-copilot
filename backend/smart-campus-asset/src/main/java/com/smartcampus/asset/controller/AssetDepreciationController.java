package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.DepreciationConfigDTO;
import com.smartcampus.asset.entity.AssetDepreciation;
import com.smartcampus.asset.service.AssetDepreciationService;
import com.smartcampus.common.model.dto.response.ApiResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资产折旧管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@RestController
@RequestMapping("/api/asset/depreciation")
@RequiredArgsConstructor
@Tag(name = "资产折旧管理", description = "折旧配置、计算、记录查询、统计分析")
public class AssetDepreciationController {

    private final AssetDepreciationService depreciationService;

    @PostMapping("/calculate")
    @Operation(summary = "计算折旧", description = "计算单个资产的月度折旧")
    @PreAuthorize("hasAuthority('asset:depreciation:calculate')")
    public ApiResult<BigDecimal> calculateDepreciation(
            @Parameter(description = "资产ID") @RequestParam Long assetId,
            @Parameter(description = "折旧日期（默认当前日期）") @RequestParam(required = false) LocalDate date) {
        LocalDate depreciationDate = date != null ? date : LocalDate.now();
        BigDecimal amount = depreciationService.calculateDepreciation(assetId, depreciationDate);
        return ApiResult.success(amount);
    }

    @PostMapping("/batch-calculate")
    @Operation(summary = "批量计算折旧", description = "批量计算所有需要折旧的资产（月度计提）")
    @PreAuthorize("hasAuthority('asset:depreciation:batch')")
    public ApiResult<Map<String, Object>> batchCalculateDepreciation(
            @Parameter(description = "折旧日期（默认当前日期）") @RequestParam(required = false) LocalDate date) {
        LocalDate depreciationDate = date != null ? date : LocalDate.now();
        int count = depreciationService.monthlyDepreciation(depreciationDate);
        
        Map<String, Object> result = new HashMap<>();
        result.put("date", depreciationDate);
        result.put("count", count);
        result.put("message", "成功计提" + count + "个资产的折旧");
        
        return ApiResult.success(result);
    }

    @GetMapping
    @Operation(summary = "查询折旧记录", description = "查询指定资产的折旧记录")
    @PreAuthorize("hasAuthority('asset:depreciation:list')")
    public ApiResult<List<AssetDepreciation>> getDepreciationRecords(
            @Parameter(description = "资产ID") @RequestParam Long assetId) {
        List<AssetDepreciation> records = depreciationService.getDepreciationRecords(assetId);
        return ApiResult.success(records);
    }

    @GetMapping("/statistics")
    @Operation(summary = "折旧统计", description = "按年度统计折旧总额")
    @PreAuthorize("hasAuthority('asset:depreciation:statistics')")
    public ApiResult<Map<String, Object>> getDepreciationStatistics(
            @Parameter(description = "年度（默认当前年度）") @RequestParam(required = false) Integer year) {
        Integer statisticYear = year != null ? year : LocalDate.now().getYear();
        BigDecimal totalAmount = depreciationService.getYearlyDepreciationAmount(statisticYear);
        
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("year", statisticYear);
        statistics.put("totalAmount", totalAmount);
        
        return ApiResult.success(statistics);
    }

    @PutMapping("/config")
    @Operation(summary = "配置折旧规则", description = "配置资产的折旧方法")
    @PreAuthorize("hasAuthority('asset:depreciation:config')")
    public ApiResult<Void> configDepreciation(@RequestBody @Validated DepreciationConfigDTO configDTO) {
        depreciationService.configDepreciation(configDTO);
        return ApiResult.success();
    }

    @GetMapping("/config")
    @Operation(summary = "查询折旧规则", description = "查询资产的折旧配置")
    @PreAuthorize("hasAuthority('asset:depreciation:view')")
    public ApiResult<com.smartcampus.asset.vo.DepreciationConfigVO> getDepreciationConfig(
            @Parameter(description = "资产ID") @RequestParam Long assetId) {
        com.smartcampus.asset.vo.DepreciationConfigVO config = depreciationService.getDepreciationConfig(assetId);
        return ApiResult.success(config);
    }
}
