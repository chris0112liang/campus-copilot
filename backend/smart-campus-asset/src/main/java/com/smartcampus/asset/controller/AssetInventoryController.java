package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.InventoryCreateDTO;
import com.smartcampus.asset.dto.InventoryDetailDTO;
import com.smartcampus.asset.entity.AssetInventory;
import com.smartcampus.asset.service.AssetInventoryService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 资产盘点管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@RestController
@RequestMapping("/api/asset/inventory")
@RequiredArgsConstructor
@Tag(name = "资产盘点管理", description = "盘点任务、明细、盘盈盘亏处理、报告生成")
public class AssetInventoryController {

    private final AssetInventoryService inventoryService;

    @PostMapping
    @Operation(summary = "创建盘点任务", description = "新建资产盘点任务")
    @PreAuthorize("hasAuthority('asset:inventory:create')")
    public ApiResult<Long> createInventory(@RequestBody @Validated InventoryCreateDTO createDTO) {
        Long inventoryId = inventoryService.createInventory(createDTO);
        return ApiResult.success(inventoryId);
    }

    @PostMapping("/{id}/detail")
    @Operation(summary = "录入盘点明细", description = "添加资产盘点明细")
    @PreAuthorize("hasAuthority('asset:inventory:detail')")
    public ApiResult<Void> addInventoryDetail(
            @Parameter(description = "盘点任务ID") @PathVariable Long id,
            @RequestBody @Validated InventoryDetailDTO detailDTO) {
        inventoryService.addInventoryDetail(id, detailDTO);
        return ApiResult.success();
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "完成盘点", description = "标记盘点任务为完成状态")
    @PreAuthorize("hasAuthority('asset:inventory:complete')")
    public ApiResult<Void> completeInventory(@Parameter(description = "盘点任务ID") @PathVariable Long id) {
        inventoryService.completeInventory(id);
        return ApiResult.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询盘点任务", description = "查询盘点任务详情及明细")
    @PreAuthorize("hasAuthority('asset:inventory:view')")
    public ApiResult<AssetInventory> getInventoryDetail(@Parameter(description = "盘点任务ID") @PathVariable Long id) {
        AssetInventory inventory = inventoryService.getInventoryDetail(id);
        return ApiResult.success(inventory);
    }

    @GetMapping
    @Operation(summary = "盘点任务列表", description = "查询所有盘点任务")
    @PreAuthorize("hasAuthority('asset:inventory:list')")
    public ApiResult<com.baomidou.mybatisplus.core.metadata.IPage<AssetInventory>> getInventoryList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<AssetInventory> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.metadata.IPage<AssetInventory> result = inventoryService.listInventories(page);
        return ApiResult.success(result);
    }

    @GetMapping("/{id}/report")
    @Operation(summary = "生成盘点报告", description = "生成资产盘点统计报告")
    @PreAuthorize("hasAuthority('asset:inventory:report')")
    public ApiResult<String> generateInventoryReport(@Parameter(description = "盘点任务ID") @PathVariable Long id) {
        String report = inventoryService.generateInventoryReport(id);
        return ApiResult.success(report);
    }

    @PostMapping("/{id}/handle-diff")
    @Operation(summary = "处理盘盈盘亏", description = "根据盘点结果更新资产数量")
    @PreAuthorize("hasAuthority('asset:inventory:handle')")
    public ApiResult<Void> handleDifference(@Parameter(description = "盘点任务ID") @PathVariable Long id) {
        inventoryService.handleDifference(id);
        return ApiResult.success();
    }
}
