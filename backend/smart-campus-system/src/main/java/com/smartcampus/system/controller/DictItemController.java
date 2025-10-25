package com.smartcampus.system.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.service.DictItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 数据字典项Controller
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Tag(name = "数据字典项管理", description = "字典项的CRUD操作，所有操作会自动清除Redis缓存")
@RestController
@RequestMapping("/api/system/dict-item")
@RequiredArgsConstructor
public class DictItemController {

    private final DictItemService dictItemService;

    /**
     * 根据字典ID查询字典项列表
     *
     * @param dictId 字典ID
     * @return 字典项列表
     */
    @Operation(summary = "根据字典ID查询字典项", description = "查询指定字典下的所有字典项（已启用）")
    @GetMapping("/dict/{dictId}")
    @RequirePermission("system:dictItem:query")
    public ApiResult<List<DictItem>> getItemsByDictId(
            @Parameter(description = "字典ID", example = "1")
            @PathVariable Long dictId) {
        List<DictItem> items = dictItemService.getItemsByDictId(dictId);
        return ApiResult.success(items);
    }

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Operation(summary = "根据字典编码查询字典项", description = "查询指定字典编码下的所有字典项（已启用）")
    @GetMapping("/code/{dictCode}")
    @RequirePermission("system:dictItem:query")
    public ApiResult<List<DictItem>> getItemsByDictCode(
            @Parameter(description = "字典编码", example = "enrollment_status")
            @PathVariable String dictCode) {
        List<DictItem> items = dictItemService.getItemsByDictCode(dictCode);
        return ApiResult.success(items);
    }

    /**
     * 查询字典项详情
     *
     * @param itemId 字典项ID
     * @return 字典项对象
     */
    @Operation(summary = "查询字典项详情", description = "根据字典项ID查询详细信息")
    @GetMapping("/{itemId}")
    @RequirePermission("system:dictItem:query")
    public ApiResult<DictItem> getDictItemById(
            @Parameter(description = "字典项ID", example = "1")
            @PathVariable Long itemId) {
        DictItem dictItem = dictItemService.getById(itemId);
        return ApiResult.success(dictItem);
    }

    /**
     * 创建字典项
     *
     * @param dictItem 字典项对象
     * @return 操作结果
     */
    @RequirePermission("system:dictItem:create")
    @Operation(summary = "创建字典项", description = "创建新的字典项，会自动清除所有字典缓存")
    @PostMapping
    public ApiResult<Void> createDictItem(@RequestBody DictItem dictItem) {
        dictItemService.createDictItem(dictItem);
        return ApiResult.success();
    }

    /**
     * 更新字典项
     *
     * @param itemId   字典项ID
     * @param dictItem 字典项对象
     * @return 操作结果
     */
    @Operation(summary = "更新字典项", description = "更新字典项信息，会自动清除所有字典缓存")
    @PutMapping("/{itemId}")
    @RequirePermission("system:dictItem:update")
    public ApiResult<Void> updateDictItem(
            @Parameter(description = "字典项ID", example = "1")
            @PathVariable Long itemId,
            @RequestBody DictItem dictItem) {
        dictItem.setItemId(itemId);
        dictItemService.updateDictItem(dictItem);
        return ApiResult.success();
    }

    /**
     * 删除字典项
     *
     * @param itemId 字典项ID
     * @return 操作结果
     */
    @Operation(summary = "删除字典项", description = "删除字典项，会自动清除所有字典缓存")
    @DeleteMapping("/{itemId}")
    @RequirePermission("system:dictItem:delete")
    public ApiResult<Void> deleteDictItem(
            @Parameter(description = "字典项ID", example = "1")
            @PathVariable Long itemId) {
        dictItemService.deleteDictItem(itemId);
        return ApiResult.success();
    }

    /**
     * 批量删除字典项
     *
     * @param itemIds 字典项ID列表
     * @return 操作结果
     */
    @Operation(summary = "批量删除字典项", description = "批量删除字典项，会自动清除所有字典缓存")
    @DeleteMapping("/batch")
    @RequirePermission("system:dictItem:delete")
    public ApiResult<Void> batchDeleteDictItems(@RequestBody List<Long> itemIds) {
        dictItemService.batchDeleteDictItems(itemIds);
        return ApiResult.success();
    }
}
