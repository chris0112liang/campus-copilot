package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.ScrapCreateDTO;
import com.smartcampus.asset.service.AssetScrapService;
import com.smartcampus.common.model.dto.response.ApiResult;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/asset/scrap")
@RequiredArgsConstructor
@Tag(name = "资产报废管理")
public class AssetScrapController {
    private final AssetScrapService scrapService;
    
    @PostMapping
    @Operation(summary = "提交报废申请")
    @PreAuthorize("hasAuthority('asset:scrap:create')")
    public ApiResult<Long> createScrap(@RequestBody ScrapCreateDTO dto) {
        return ApiResult.success(scrapService.createScrap(dto));
    }
    
    @PostMapping("/{id}/approve")
    @Operation(summary = "审批报废")
    @PreAuthorize("hasAuthority('asset:scrap:approve')")
    public ApiResult<Void> approveScrap(@PathVariable Long id, @RequestParam(required=false) String remark) {
        scrapService.approveScrap(id, remark);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回报废")
    @PreAuthorize("hasAuthority('asset:scrap:reject')")
    public ApiResult<Void> rejectScrap(@PathVariable Long id, @RequestParam String reason) {
        scrapService.rejectScrap(id, reason);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/dispose")
    @Operation(summary = "处置报废资产")
    @PreAuthorize("hasAuthority('asset:scrap:dispose')")
    public ApiResult<Void> disposeScrap(
            @PathVariable Long id,
            @RequestParam String disposalMethod,
            @RequestParam BigDecimal disposalValue) {
        scrapService.disposeScrap(id, disposalMethod, disposalValue);
        return ApiResult.success();
    }
    
    @GetMapping
    @Operation(summary = "查询报废列表")
    @PreAuthorize("hasAuthority('asset:scrap:list')")
    public ApiResult<Void> queryScraps() {
        return ApiResult.success();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询报废详情")
    @PreAuthorize("hasAuthority('asset:scrap:view')")
    public ApiResult<Void> getScrapDetail(@PathVariable Long id) {
        return ApiResult.success();
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "报废统计", description = "按状态统计报废记录数量")
    @PreAuthorize("hasAuthority('asset:scrap:statistics')")
    public ApiResult<Map<String, Long>> getScrapStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        for (com.smartcampus.asset.enums.ScrapStatus status : com.smartcampus.asset.enums.ScrapStatus.values()) {
            Long count = scrapService.countByStatus(status);
            statistics.put(status.getCode(), count);
        }
        return ApiResult.success(statistics);
    }
}
