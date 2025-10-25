package com.smartcampus.file.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.annotation.OperationLog;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.dto.FileInfoVO;
import com.smartcampus.file.service.FilePermissionService;
import com.smartcampus.file.service.FileService;
import com.smartcampus.common.util.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传、下载、删除等功能")
public class FileController {

    private final FileService fileService;
    private final FilePermissionService permissionService;

    /**
     * 上传单个文件
     */
    @OperationLog(module = "文件管理", type = "INSERT", description = "上传文件")
    @Operation(summary = "上传文件", description = "上传单个文件")
    @RequirePermission("file:file:upload")
    @PostMapping("/upload")
    public ApiResult<FileInfoVO> uploadFile(
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "业务类型") @RequestParam(required = false) String businessType,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long businessId) {
        
        FileInfo fileInfo = fileService.uploadFile(file, businessType, businessId);
        return ApiResult.success(fileService.getFileInfo(fileInfo.getId()));
    }

    /**
     * 批量上传文件
     */
    @Operation(summary = "批量上传文件", description = "批量上传多个文件")
    @RequirePermission("file:file:upload")
    @PostMapping("/upload/batch")
    public ApiResult<List<FileInfoVO>> uploadFiles(
            @RequestParam("files") List<MultipartFile> files,
            @Parameter(description = "业务类型") @RequestParam(required = false) String businessType,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long businessId) {
        
        List<FileInfo> fileInfos = fileService.uploadFiles(files, businessType, businessId);
        List<FileInfoVO> voList = fileInfos.stream()
                .map(f -> fileService.getFileInfo(f.getId()))
                .collect(Collectors.toList());
        return ApiResult.success(voList);
    }

    /**
     * 下载文件
     */
    @Operation(summary = "下载文件", description = "根据文件ID下载文件")
    @RequirePermission("file:file:download")
    @GetMapping("/{fileId}")
    public void downloadFile(
            @PathVariable Long fileId,
            HttpServletResponse response) throws IOException {
        
        // 1. 获取文件信息
        FileInfoVO fileInfoVO = fileService.getFileInfo(fileId);
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        
        // 2. 权限检查
        Long currentUserId;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\"}");
            return;
        }
        
        if (!permissionService.canDownload(currentUserId, fileInfo)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"code\":403,\"message\":\"无权限下载该文件\"}");
            return;
        }
        
        // 3. 下载文件
        byte[] fileData = fileService.downloadFile(fileId);

        response.setContentType(fileInfoVO.getFileType());
        response.setHeader("Content-Disposition", 
                "attachment; filename=\"" + fileInfoVO.getOriginalName() + "\"");
        response.setContentLength(fileData.length);
        response.getOutputStream().write(fileData);
        response.getOutputStream().flush();
    }

    /**
     * 删除文件
     */
    @OperationLog(module = "文件管理", type = "DELETE", description = "删除文件")
    @Operation(summary = "删除文件", description = "根据文件ID删除文件")
    @RequirePermission("file:file:delete")
    @DeleteMapping("/{fileId}")
    public ApiResult<Void> deleteFile(@PathVariable Long fileId) {
        // 1. 获取当前用户ID
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        // 2. 获取文件信息
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        
        // 3. 权限检查
        if (!permissionService.canDelete(currentUserId, fileInfo)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权限删除该文件");
        }
        
        // 4. 删除文件
        fileService.deleteFile(fileId);
        return ApiResult.success();
    }

    /**
     * 批量删除文件
     */
    @Operation(summary = "批量删除文件", description = "批量删除多个文件")
    @RequirePermission("file:file:delete")
    @DeleteMapping("/batch")
    public ApiResult<Void> deleteFiles(@RequestBody List<Long> fileIds) {
        fileService.deleteFiles(fileIds);
        return ApiResult.success();
    }

    /**
     * 获取文件详情
     */
    @Operation(summary = "获取文件详情", description = "根据文件ID获取详细信息")
    @RequirePermission("file:file:query")
    @GetMapping("/info/{fileId}")
    public ApiResult<FileInfoVO> getFileInfo(@PathVariable Long fileId) {
        return ApiResult.success(fileService.getFileInfo(fileId));
    }

    /**
     * 分页查询文件列表
     */
    @Operation(summary = "分页查询文件", description = "分页查询文件列表")
    @RequirePermission("file:file:query")
    @GetMapping("/page")
    public ApiResult<Page<FileInfoVO>> pageFiles(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "业务类型") @RequestParam(required = false) String businessType) {
        
        return ApiResult.success(fileService.pageFiles(pageNum, pageSize, businessType));
    }

    /**
     * 根据业务查询文件列表
     */
    @Operation(summary = "查询业务文件", description = "根据业务类型和业务ID查询文件列表")
    @RequirePermission("file:file:query")
    @GetMapping("/business")
    public ApiResult<List<FileInfoVO>> listByBusiness(
            @Parameter(description = "业务类型") @RequestParam String businessType,
            @Parameter(description = "业务ID") @RequestParam Long businessId) {
        
        return ApiResult.success(fileService.listByBusiness(businessType, businessId));
    }
}
