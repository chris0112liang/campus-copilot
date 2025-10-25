package com.smartcampus.asset.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.AssetCreateDTO;
import com.smartcampus.asset.dto.AssetImportResultDTO;
import com.smartcampus.asset.dto.AssetQueryDTO;
import com.smartcampus.asset.dto.AssetUpdateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.enums.AssetCategory;
import com.smartcampus.asset.service.AssetService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资产台账管理Controller
 *
 * @author BaSui
 * @date 2025-10-18
 */
@RestController
@RequestMapping("/api/asset")
@RequiredArgsConstructor
@Tag(name = "资产台账管理", description = "资产台账CRUD、统计、导入导出")
public class AssetController {

    private final AssetService assetService;

    @PostMapping
    @Operation(summary = "创建资产", description = "新增资产到台账")
    @PreAuthorize("hasAuthority('asset:asset:create')")
    public ApiResult<Long> createAsset(@RequestBody @Validated AssetCreateDTO createDTO) {
        Long assetId = assetService.createAsset(createDTO);
        return ApiResult.success(assetId);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新资产", description = "更新资产信息")
    @PreAuthorize("hasAuthority('asset:asset:update')")
    public ApiResult<Void> updateAsset(
            @Parameter(description = "资产ID") @PathVariable Long id,
            @RequestBody @Validated AssetUpdateDTO updateDTO) {
        assetService.updateAsset(id, updateDTO);
        return ApiResult.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除资产", description = "删除资产（在用状态不允许删除）")
    @PreAuthorize("hasAuthority('asset:asset:delete')")
    public ApiResult<Void> deleteAsset(@Parameter(description = "资产ID") @PathVariable Long id) {
        assetService.deleteAsset(id);
        return ApiResult.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询资产详情", description = "根据ID查询资产详情")
    @PreAuthorize("hasAuthority('asset:asset:view')")
    public ApiResult<Asset> getAssetById(@Parameter(description = "资产ID") @PathVariable Long id) {
        Asset asset = assetService.getAssetById(id);
        return ApiResult.success(asset);
    }

    @GetMapping
    @Operation(summary = "分页查询资产列表", description = "根据条件分页查询资产")
    @PreAuthorize("hasAuthority('asset:asset:list')")
    public ApiResult<IPage<Asset>> queryAssets(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "查询条件") @ModelAttribute AssetQueryDTO queryDTO) {
        Page<Asset> page = new Page<>(pageNum, pageSize);
        IPage<Asset> result = assetService.queryAssets(page, queryDTO);
        return ApiResult.success(result);
    }

    @GetMapping("/export")
    @Operation(summary = "导出资产数据", description = "根据条件导出资产列表（CSV格式）")
    @PreAuthorize("hasAuthority('asset:asset:export')")
    public ApiResult<List<Asset>> exportAssets(@ModelAttribute AssetQueryDTO queryDTO) {
        List<Asset> assets = assetService.exportAssets(queryDTO);
        return ApiResult.success(assets);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入资产", description = "从CSV文件批量导入资产数据")
    @PreAuthorize("hasAuthority('asset:asset:import')")
    public ApiResult<AssetImportResultDTO> importAssets(
            @Parameter(description = "CSV文件") @RequestParam("file") MultipartFile file) {
        AssetImportResultDTO result = assetService.importAssets(file);
        return ApiResult.success(result);
    }

    @GetMapping("/statistics")
    @Operation(summary = "资产统计", description = "按分类统计资产数量")
    @PreAuthorize("hasAuthority('asset:asset:statistics')")
    public ApiResult<Map<String, Long>> getStatistics() {
        Map<String, Long> statistics = new HashMap<>();
        for (AssetCategory category : AssetCategory.values()) {
            Long count = assetService.countByCategory(category);
            statistics.put(category.name(), count);
        }
        return ApiResult.success(statistics);
    }
}
