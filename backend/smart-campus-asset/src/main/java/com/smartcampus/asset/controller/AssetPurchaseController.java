package com.smartcampus.asset.controller;

import com.smartcampus.asset.dto.PurchaseCreateDTO;
import com.smartcampus.asset.enums.PurchaseStatus;
import com.smartcampus.asset.service.AssetPurchaseService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.HashMap;
import java.util.Map;

/**
 * 采购管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@RestController
@RequestMapping("/api/asset/purchase")
@RequiredArgsConstructor
@Tag(name = "采购管理", description = "采购申请、审批、驳回、统计")
public class AssetPurchaseController {

    private final AssetPurchaseService purchaseService;

    @PostMapping
    @Operation(summary = "创建采购申请", description = "提交新的资产采购申请")
    @PreAuthorize("hasAuthority('asset:purchase:create')")
    public ApiResult<Long> createPurchase(@RequestBody @Validated PurchaseCreateDTO createDTO) {
        Long purchaseId = purchaseService.createPurchase(createDTO);
        return ApiResult.success(purchaseId);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审批采购", description = "审批通过采购申请")
    @PreAuthorize("hasAuthority('asset:purchase:approve')")
    public ApiResult<Void> approvePurchase(
            @Parameter(description = "采购申请ID") @PathVariable Long id,
            @Parameter(description = "审批意见") @RequestParam(required = false) String remark) {
        purchaseService.approvePurchase(id, remark);
        return ApiResult.success();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回采购", description = "驳回采购申请")
    @PreAuthorize("hasAuthority('asset:purchase:reject')")
    public ApiResult<Void> rejectPurchase(
            @Parameter(description = "采购申请ID") @PathVariable Long id,
            @Parameter(description = "驳回原因") @RequestParam String reason) {
        purchaseService.rejectPurchase(id, reason);
        return ApiResult.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新采购申请", description = "更新采购申请信息")
    @PreAuthorize("hasAuthority('asset:purchase:update')")
    public ApiResult<Void> updatePurchase(
            @Parameter(description = "采购申请ID") @PathVariable Long id,
            @RequestBody @Validated com.smartcampus.asset.dto.PurchaseUpdateDTO updateDTO) {
        updateDTO.setId(id);
        purchaseService.updatePurchase(updateDTO);
        return ApiResult.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询采购详情", description = "查询采购申请详情")
    @PreAuthorize("hasAuthority('asset:purchase:view')")
    public ApiResult<com.smartcampus.asset.entity.AssetPurchase> getPurchaseDetail(
            @Parameter(description = "采购申请ID") @PathVariable Long id) {
        com.smartcampus.asset.entity.AssetPurchase purchase = purchaseService.getPurchaseById(id);
        return ApiResult.success(purchase);
    }

    @GetMapping
    @Operation(summary = "查询采购列表", description = "查询采购申请列表")
    @PreAuthorize("hasAuthority('asset:purchase:list')")
    public ApiResult<com.baomidou.mybatisplus.core.metadata.IPage<com.smartcampus.asset.entity.AssetPurchase>> queryPurchases(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "查询条件") @ModelAttribute com.smartcampus.asset.dto.PurchaseQueryDTO queryDTO) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<com.smartcampus.asset.entity.AssetPurchase> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.metadata.IPage<com.smartcampus.asset.entity.AssetPurchase> result = 
                purchaseService.listPurchases(page, queryDTO);
        return ApiResult.success(result);
    }

    @GetMapping("/statistics")
    @Operation(summary = "采购统计", description = "按状态统计采购申请数量")
    @PreAuthorize("hasAuthority('asset:purchase:statistics')")
    public ApiResult<Map<String, Long>> getPurchaseStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        for (PurchaseStatus status : PurchaseStatus.values()) {
            Long count = purchaseService.countByStatus(status);
            statistics.put(status.name(), count);
        }
        return ApiResult.success(statistics);
    }
}
