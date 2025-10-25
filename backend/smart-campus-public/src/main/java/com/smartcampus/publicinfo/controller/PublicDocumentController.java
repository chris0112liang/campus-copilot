package com.smartcampus.publicinfo.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.publicinfo.dto.PublicDocumentQueryDTO;
import com.smartcampus.publicinfo.service.PublicDocumentService;
import com.smartcampus.publicinfo.vo.PublicDocumentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 公开文件Controller（无需登录）
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RestController
@RequestMapping("/api/public/documents")
@RequiredArgsConstructor
@Tag(name = "公开文件管理", description = "官网公开文件接口（无需登录）")
public class PublicDocumentController {

    private final PublicDocumentService publicDocumentService;

    @GetMapping("/page")
    @Operation(summary = "分页查询公开文件", description = "无需登录，支持多条件查询")
    public ApiResult<Page<PublicDocumentVO>> page(PublicDocumentQueryDTO dto) {
        return ApiResult.success(publicDocumentService.pagePublic(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询文件详情", description = "无需登录，自动增加浏览次数")
    public ApiResult<PublicDocumentVO> getById(
            @Parameter(description = "文件ID", required = true) 
            @PathVariable Long id) {
        // 增加浏览次数
        publicDocumentService.incrementViews(id);
        return ApiResult.success(publicDocumentService.getPublicById(id));
    }

    @GetMapping("/latest")
    @Operation(summary = "查询最新文件", description = "无需登录，按发布日期倒序")
    public ApiResult<List<PublicDocumentVO>> listLatest(
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(publicDocumentService.listLatest(limit));
    }

    @GetMapping("/top")
    @Operation(summary = "查询置顶文件", description = "无需登录")
    public ApiResult<List<PublicDocumentVO>> listTop() {
        return ApiResult.success(publicDocumentService.listTop());
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "按类别查询文件", description = "无需登录")
    public ApiResult<List<PublicDocumentVO>> listByCategory(
            @Parameter(description = "类别: 政策文件/规章制度/年度报告", required = true) 
            @PathVariable String category,
            @Parameter(description = "数量限制", example = "10") 
            @RequestParam(defaultValue = "10") Integer limit) {
        return ApiResult.success(publicDocumentService.listByCategory(category, limit));
    }

    @PostMapping("/{id}/download")
    @Operation(summary = "记录下载次数", description = "无需登录，前端下载前调用")
    public ApiResult<Void> recordDownload(
            @Parameter(description = "文件ID", required = true) 
            @PathVariable Long id) {
        publicDocumentService.incrementDownloads(id);
        return ApiResult.success();
    }
}
