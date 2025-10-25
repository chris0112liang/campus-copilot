package com.smartcampus.file.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.dto.FileInfoVO;
import com.smartcampus.file.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 报修图片管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@RestController
@RequestMapping("/api/repair/images")
@RequiredArgsConstructor
@Tag(name = "报修图片管理", description = "宿舍报修图片上传功能")
public class RepairImageController {

    private final FileService fileService;

    /**
     * 上传报修图片（支持多张）
     */
    @OperationLog(module = "报修管理", type = "INSERT", description = "上传报修图片")
    @RequirePermission("file:repair:upload")
    @PostMapping("/upload")
    @Operation(summary = "上传报修图片", description = "上传宿舍报修问题图片（支持批量）")
    public ApiResult<List<FileInfoVO>> uploadRepairImages(
            @RequestParam("files") List<MultipartFile> files,
            @Parameter(description = "报修ID") @RequestParam(required = false) Long repairId) {
        
        // 批量上传文件
        List<FileInfo> fileInfos = fileService.uploadFiles(files, "REPAIR", repairId);
        
        
        // 转换为VO并返回
        List<FileInfoVO> voList = fileInfos.stream()
                .map(f -> fileService.getFileInfo(f.getId()))
                .collect(Collectors.toList());
        
        return ApiResult.success(voList);
    }

    /**
     * 获取报修的所有图片
     */
    @RequirePermission("file:repair:query")
    @GetMapping("/{repairId}")
    @Operation(summary = "获取报修图片", description = "获取指定报修的所有图片")
    public ApiResult<List<FileInfoVO>> getRepairImages(
            @PathVariable Long repairId) {
        
        List<FileInfoVO> images = fileService.listByBusiness("REPAIR", repairId);
        return ApiResult.success(images);
    }

    /**
     * 删除报修图片
     */
    @OperationLog(module = "报修管理", type = "DELETE", description = "删除报修图片")
    @RequirePermission("file:repair:delete")
    @DeleteMapping("/{imageId}")
    @Operation(summary = "删除报修图片", description = "删除指定的报修图片")
    public ApiResult<Void> deleteRepairImage(
            @PathVariable Long imageId,
            @Parameter(description = "报修ID") @RequestParam Long repairId) {
        
        fileService.deleteFile(imageId);
        
        
        return ApiResult.success();
    }
}
