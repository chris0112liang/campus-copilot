package com.smartcampus.file.controller;

import com.smartcampus.common.model.dto.response.ApiResult;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import com.smartcampus.file.service.ImagePreviewService;
import com.smartcampus.file.service.OfficePreviewService;
import com.smartcampus.file.service.PDFPreviewService;
import com.smartcampus.file.config.FileConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件预览控制器
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 文件预览、缩略图生成、文本提取等功能
 */
@Slf4j
@RestController
@RequestMapping("/api/files/preview")
@RequiredArgsConstructor
@Tag(name = "文件预览", description = "文件预览、缩略图生成、文本提取API")
public class FilePreviewController {

    private final FileService fileService;
    private final ImagePreviewService imagePreviewService;
    private final PDFPreviewService pdfPreviewService;
    private final OfficePreviewService officePreviewService;
    private final FileConfig fileConfig;

    @Operation(summary = "获取图片缩略图", description = "生成指定尺寸的图片缩略图")
    @RequirePermission("file:preview:query")
    @GetMapping("/thumbnail/{fileId}")
    public ResponseEntity<byte[]> getThumbnail(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "缩略图宽度，默认200") @RequestParam(defaultValue = "200") Integer width,
            @Parameter(description = "缩略图高度，默认200") @RequestParam(defaultValue = "200") Integer height) throws IOException {

        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        // 检查是否为图片
        if (!imagePreviewService.isImage(fileInfo.getFileType())) {
            return ResponseEntity.badRequest().build();
        }

        byte[] thumbnail = imagePreviewService.generateThumbnail(fullPath, width, height);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(thumbnail.length);

        return new ResponseEntity<>(thumbnail, headers, HttpStatus.OK);
    }

    @Operation(summary = "压缩图片", description = "按质量压缩图片")
    @RequirePermission("file:preview:query")
    @GetMapping("/image/compress/{fileId}")
    public ResponseEntity<byte[]> compressImage(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "压缩质量（0-1），默认0.8") @RequestParam(defaultValue = "0.8") Double quality) throws IOException {

        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        if (!imagePreviewService.isImage(fileInfo.getFileType())) {
            return ResponseEntity.badRequest().build();
        }

        byte[] compressed = imagePreviewService.compressImage(fullPath, quality);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(compressed.length);

        return new ResponseEntity<>(compressed, headers, HttpStatus.OK);
    }

    @Operation(summary = "获取PDF页面图片", description = "将PDF指定页转换为图片")
    @RequirePermission("file:preview:query")
    @GetMapping("/pdf/page/{fileId}")
    public ResponseEntity<byte[]> getPDFPage(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "页码（从0开始），默认0") @RequestParam(defaultValue = "0") Integer pageIndex) throws IOException {

        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        if (!pdfPreviewService.isPDF(fileInfo.getFileType())) {
            return ResponseEntity.badRequest().build();
        }

        byte[] image = pdfPreviewService.convertPageToImage(fullPath, pageIndex);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_PNG);
        headers.setContentLength(image.length);

        return new ResponseEntity<>(image, headers, HttpStatus.OK);
    }

    @Operation(summary = "获取PDF信息", description = "获取PDF文件的页数和其他信息")
    @RequirePermission("file:preview:query")
    @GetMapping("/pdf/info/{fileId}")
    public ApiResult<Map<String, Object>> getPDFInfo(@Parameter(description = "文件ID") @PathVariable Long fileId) throws IOException {
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        if (!pdfPreviewService.isPDF(fileInfo.getFileType())) {
            return ApiResult.error(400, "文件不是PDF格式");
        }

        int pageCount = pdfPreviewService.getPageCount(fullPath);

        Map<String, Object> info = new HashMap<>();
        info.put("fileId", fileId);
        info.put("fileName", fileInfo.getOriginalName());
        info.put("pageCount", pageCount);
        info.put("fileSize", fileInfo.getFileSize());

        return ApiResult.success(info);
    }

    @Operation(summary = "提取PDF文本", description = "提取PDF文件的文本内容")
    @RequirePermission("file:preview:query")
    @GetMapping("/pdf/text/{fileId}")
    public ApiResult<String> extractPDFText(@Parameter(description = "文件ID") @PathVariable Long fileId) throws IOException {
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        if (!pdfPreviewService.isPDF(fileInfo.getFileType())) {
            return ApiResult.error(400, "文件不是PDF格式");
        }

        String text = pdfPreviewService.extractText(fullPath);
        return ApiResult.success(text);
    }

    @Operation(summary = "提取Office文档文本", description = "提取Word/Excel/PPT的文本内容")
    @RequirePermission("file:preview:query")
    @GetMapping("/office/text/{fileId}")
    public ApiResult<String> extractOfficeText(@Parameter(description = "文件ID") @PathVariable Long fileId) throws IOException {
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        String text;
        if (officePreviewService.isWord(fileInfo.getFileType())) {
            text = officePreviewService.extractTextFromWord(fullPath);
        } else if (officePreviewService.isExcel(fileInfo.getFileType())) {
            text = officePreviewService.extractTextFromExcel(fullPath);
        } else if (officePreviewService.isPowerPoint(fileInfo.getFileType())) {
            text = officePreviewService.extractTextFromPowerPoint(fullPath);
        } else {
            return ApiResult.error(400, "文件不是Office文档格式");
        }

        return ApiResult.success(text);
    }

    @Operation(summary = "获取图片信息", description = "获取图片的宽度、高度、格式等信息")
    @RequirePermission("file:preview:query")
    @GetMapping("/image/info/{fileId}")
    public ApiResult<String> getImageInfo(@Parameter(description = "文件ID") @PathVariable Long fileId) throws IOException {
        FileInfo fileInfo = fileService.getFileInfoEntity(fileId);
        String basePath = getBasePath();
        String fullPath = basePath + File.separator + fileInfo.getFilePath();

        if (!imagePreviewService.isImage(fileInfo.getFileType())) {
            return ApiResult.error(400, "文件不是图片格式");
        }

        String info = imagePreviewService.getImageInfo(fullPath);
        return ApiResult.success(info);
    }

    /**
     * 获取文件存储基础路径
     * 从FileConfig配置中读取
     */
    private String getBasePath() {
        return fileConfig.getStorage().getLocal().getBasePath();
    }
}
