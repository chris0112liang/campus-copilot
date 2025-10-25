package com.smartcampus.data.controller;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.data.dto.DashboardDataDTO;
import com.smartcampus.data.service.BiDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * BI看板控制器
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Tag(name = "BI看板", description = "商业智能报表与数据可视化API")
@RestController
@RequestMapping("/data/bi-dashboard")
@RequiredArgsConstructor
public class BiDashboardController {

    private final BiDashboardService biDashboardService;

    @Operation(summary = "获取招生数据看板", description = "获取指定年份的招生数据统计")
    @GetMapping("/enrollment/{year}")
    public ApiResult<DashboardDataDTO> getEnrollmentDashboard(
            @Parameter(description = "年份，如2025") @PathVariable Integer year) {
        DashboardDataDTO result = biDashboardService.getEnrollmentDashboard(year);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取教学质量看板", description = "获取指定学期的教学质量数据")
    @GetMapping("/teaching-quality/{semester}")
    public ApiResult<DashboardDataDTO> getTeachingQualityDashboard(
            @Parameter(description = "学期，如2025-1") @PathVariable String semester) {
        DashboardDataDTO result = biDashboardService.getTeachingQualityDashboard(semester);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取就业数据看板", description = "获取指定年份的就业数据统计")
    @GetMapping("/employment/{year}")
    public ApiResult<DashboardDataDTO> getEmploymentDashboard(
            @Parameter(description = "毕业年份，如2025") @PathVariable Integer year) {
        DashboardDataDTO result = biDashboardService.getEmploymentDashboard(year);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取财务数据看板", description = "获取指定年份的财务数据统计")
    @GetMapping("/finance/{year}")
    public ApiResult<DashboardDataDTO> getFinanceDashboard(
            @Parameter(description = "年份，如2025") @PathVariable Integer year) {
        DashboardDataDTO result = biDashboardService.getFinanceDashboard(year);
        return ApiResult.success(result);
    }

    @Operation(summary = "获取自定义看板数据", description = "根据看板编码和参数获取自定义看板数据")
    @PostMapping("/custom/{dashboardCode}")
    public ApiResult<DashboardDataDTO> getCustomDashboard(
            @Parameter(description = "看板编码") @PathVariable String dashboardCode,
            @Parameter(description = "查询参数") @RequestBody Map<String, Object> params) {
        DashboardDataDTO result = biDashboardService.getCustomDashboard(dashboardCode, params);
        return ApiResult.success(result);
    }

    @Operation(summary = "刷新看板缓存", description = "手动刷新指定看板的缓存数据")
    @PostMapping("/refresh/{dashboardCode}")
    public ApiResult<Void> refreshDashboardCache(
            @Parameter(description = "看板编码") @PathVariable String dashboardCode) {
        biDashboardService.refreshDashboardCache(dashboardCode);
        return ApiResult.success();
    }
}
