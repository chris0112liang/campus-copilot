package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.MaintenanceCreateDTO;
import com.smartcampus.asset.service.AssetMaintenanceService;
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
@RequestMapping("/api/asset/maintenance")
@RequiredArgsConstructor
@Tag(name = "设备维修管理")
public class AssetMaintenanceController {
    private final AssetMaintenanceService maintenanceService;
    
    @PostMapping
    @Operation(summary = "提交维修申请")
    @PreAuthorize("hasAuthority('asset:maintenance:create')")
    public ApiResult<Long> createMaintenance(@RequestBody MaintenanceCreateDTO dto) {
        return ApiResult.success(maintenanceService.createMaintenance(dto));
    }
    
    @PostMapping("/{id}/assign")
    @Operation(summary = "派单维修")
    @PreAuthorize("hasAuthority('asset:maintenance:assign')")
    public ApiResult<Void> assignMaintenance(@PathVariable Long id, @RequestParam Long technicianId) {
        maintenanceService.assignMaintenance(id, technicianId);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/complete")
    @Operation(summary = "完成维修")
    @PreAuthorize("hasAuthority('asset:maintenance:complete')")
    public ApiResult<Void> completeMaintenance(
            @PathVariable Long id,
            @RequestParam BigDecimal cost,
            @RequestParam String description) {
        maintenanceService.completeMaintenance(id, cost, description);
        return ApiResult.success();
    }
    
    @PostMapping("/{id}/accept")
    @Operation(summary = "验收维修")
    @PreAuthorize("hasAuthority('asset:maintenance:accept')")
    public ApiResult<Void> acceptMaintenance(@PathVariable Long id) {
        maintenanceService.acceptMaintenance(id);
        return ApiResult.success();
    }
    
    @GetMapping
    @Operation(summary = "查询维修列表")
    @PreAuthorize("hasAuthority('asset:maintenance:list')")
    public ApiResult<Void> queryMaintenances() {
        return ApiResult.success();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "查询维修详情")
    @PreAuthorize("hasAuthority('asset:maintenance:view')")
    public ApiResult<Void> getMaintenanceDetail(@PathVariable Long id) {
        return ApiResult.success();
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "维修统计", description = "按状态统计维修记录数量")
    @PreAuthorize("hasAuthority('asset:maintenance:statistics')")
    public ApiResult<Map<String, Long>> getMaintenanceStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        for (com.smartcampus.asset.enums.MaintenanceStatus status : com.smartcampus.asset.enums.MaintenanceStatus.values()) {
            Long count = maintenanceService.countByStatus(status);
            statistics.put(status.getCode(), count);
        }
        return ApiResult.success(statistics);
    }
}
