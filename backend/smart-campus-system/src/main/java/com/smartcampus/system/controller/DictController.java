package com.smartcampus.system.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.system.entity.Dict;
import com.smartcampus.system.entity.DictItem;
import com.smartcampus.system.service.DictService;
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
 * 数据字典Controller
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Tag(name = "数据字典管理", description = "数据字典分类和字典项管理")
@RestController
@RequestMapping("/api/system/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;

    /**
     * 查询所有字典分类
     *
     * @return 字典分类列表
     */
    @Operation(summary = "查询所有字典分类", description = "查询所有启用状态的字典分类")
    @RequirePermission("system:dict:query")
    @GetMapping
    public ApiResult<List<Dict>> listDicts() {
        List<Dict> dicts = dictService.list();
        return ApiResult.success(dicts);
    }

    /**
     * 根据字典编码获取字典项（公开接口，前端调用）
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Operation(summary = "根据字典编码获取字典项", description = "前端统一调用此接口获取字典项，支持Redis缓存")
    @GetMapping("/{dictCode}/items")
    public ApiResult<List<DictItem>> getDictItems(
            @Parameter(description = "字典编码", example = "enrollment_status")
            @PathVariable String dictCode) {
        List<DictItem> items = dictService.getDictItems(dictCode);
        return ApiResult.success(items);
    }

    /**
     * 根据字典ID查询字典详情
     *
     * @param dictId 字典ID
     * @return 字典对象
     */
    @Operation(summary = "查询字典详情", description = "根据字典ID查询字典详情")
    @RequirePermission("system:dict:query")
    @GetMapping("/{dictId}")
    public ApiResult<Dict> getDictById(
            @Parameter(description = "字典ID", example = "1")
            @PathVariable Long dictId) {
        Dict dict = dictService.getById(dictId);
        return ApiResult.success(dict);
    }

    /**
     * 创建字典分类
     *
     * @param dict 字典对象
     * @return 操作结果
     */
    @Operation(summary = "创建字典分类", description = "创建新的字典分类，会清除所有字典缓存")
    @RequirePermission("system:dict:create")
    @PostMapping
    public ApiResult<Void> createDict(@RequestBody Dict dict) {
        dictService.createDict(dict);
        return ApiResult.success();
    }

    /**
     * 更新字典分类
     *
     * @param dictId 字典ID
     * @param dict   字典对象
     * @return 操作结果
     */
    @Operation(summary = "更新字典分类", description = "更新字典分类信息，会清除所有字典缓存")
    @RequirePermission("system:dict:update")
    @PutMapping("/{dictId}")
    public ApiResult<Void> updateDict(
            @Parameter(description = "字典ID", example = "1")
            @PathVariable Long dictId,
            @RequestBody Dict dict) {
        dict.setDictId(dictId);
        dictService.updateDict(dict);
        return ApiResult.success();
    }

    /**
     * 删除字典分类（级联删除字典项）
     *
     * @param dictId 字典ID
     * @return 操作结果
     */
    @Operation(summary = "删除字典分类", description = "删除字典分类，会级联删除关联的字典项，并清除所有字典缓存")
    @RequirePermission("system:dict:delete")
    @DeleteMapping("/{dictId}")
    public ApiResult<Void> deleteDict(
            @Parameter(description = "字典ID", example = "1")
            @PathVariable Long dictId) {
        dictService.deleteDict(dictId);
        return ApiResult.success();
    }

    /**
     * 刷新字典缓存
     *
     * @param dictCode 字典编码
     * @return 操作结果
     */
    @Operation(summary = "刷新字典缓存", description = "手动清除指定字典的Redis缓存")
    @RequirePermission("system:dict:refresh")
    @PostMapping("/{dictCode}/refresh")
    public ApiResult<Void> refreshCache(
            @Parameter(description = "字典编码", example = "enrollment_status")
            @PathVariable String dictCode) {
        dictService.refreshCache(dictCode);
        return ApiResult.success();
    }
}
