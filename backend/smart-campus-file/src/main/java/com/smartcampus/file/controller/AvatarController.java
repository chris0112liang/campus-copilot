package com.smartcampus.file.controller;

import com.smartcampus.common.core.annotation.OperationLog;

import com.smartcampus.common.core.annotation.RequirePermission;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.service.FileService;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户头像管理控制器
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@RestController
@RequestMapping("/api/avatar")
@RequiredArgsConstructor
@Tag(name = "用户头像管理", description = "用户头像上传、更新功能")
public class AvatarController {

    private final FileService fileService;
    private final UserService userService;

    /**
     * 上传用户头像
     */
    @OperationLog(module = "用户头像", type = "INSERT", description = "上传头像")
    @Operation(summary = "上传头像", description = "上传用户头像图片")
    @RequirePermission("file:avatar:upload")
    @PostMapping("/upload")
    public ApiResult<String> uploadAvatar(
            @RequestParam("file") MultipartFile file) {
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录");
        }
        
        // 上传文件
        FileInfo fileInfo = fileService.uploadFile(file, "AVATAR", userId);
        
        // 返回文件访问URL
        String fileUrl = fileService.getFileUrl(fileInfo.getId());
        
        // 更新用户表的avatar字段
        userService.updateAvatar(userId, fileUrl);
        log.info("用户上传头像成功: userId={}, fileId={}, fileUrl={}", userId, fileInfo.getId(), fileUrl);
        
        return ApiResult.success(fileUrl);
    }

    /**
     * 更新用户头像
     */
    @OperationLog(module = "用户头像", type = "UPDATE", description = "更新头像")
    @Operation(summary = "更新头像", description = "更新用户头像（删除旧头像，上传新头像）")
    @RequirePermission("file:avatar:upload")
    @PutMapping("/update")
    public ApiResult<String> updateAvatar(
            @RequestParam("file") MultipartFile file) {
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录");
        }
        
        // 查询用户的旧头像URL
        User user = userService.getUserById(userId);
        String oldAvatarUrl = user != null ? user.getAvatar() : null;
        
        // 如果有旧头像，尝试删除（通过URL解析文件ID）
        if (oldAvatarUrl != null && !oldAvatarUrl.isEmpty()) {
            try {
                // 从URL解析文件ID并删除旧头像
                Long oldFileId = fileService.getFileIdFromUrl(oldAvatarUrl);
                if (oldFileId != null) {
                    fileService.deleteFile(oldFileId);
                    log.info("旧头像已删除: userId={}, fileId={}, url={}", userId, oldFileId, oldAvatarUrl);
                } else {
                    log.warn("无法从URL解析文件ID，跳过删除: {}", oldAvatarUrl);
                }
            } catch (Exception e) {
                // 旧头像删除失败不影响新头像上传
                log.warn("删除旧头像失败：userId={}, oldAvatarUrl={}", userId, oldAvatarUrl, e);
            }
        }
        
        // 上传新头像
        FileInfo fileInfo = fileService.uploadFile(file, "AVATAR", userId);
        String fileUrl = fileService.getFileUrl(fileInfo.getId());
        
        // 更新用户表的avatar字段
        userService.updateAvatar(userId, fileUrl);
        log.info("用户更新头像成功: userId={}, fileId={}, fileUrl={}", userId, fileInfo.getId(), fileUrl);
        
        return ApiResult.success(fileUrl);
    }

    /**
     * 删除用户头像
     */
    @OperationLog(module = "用户头像", type = "DELETE", description = "删除头像")
    @Operation(summary = "删除头像", description = "删除用户头像（恢复默认头像）")
    @RequirePermission("file:avatar:upload")
    @DeleteMapping
    public ApiResult<Void> deleteAvatar() {
        
        // 获取当前用户ID
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录");
        }
        
        // 查询用户的头像URL
        User user = userService.getUserById(userId);
        String avatarUrl = user != null ? user.getAvatar() : null;
        
        if (avatarUrl != null && !avatarUrl.isEmpty()) {
            try {
                // 从URL解析文件ID并删除头像
                Long fileId = fileService.getFileIdFromUrl(avatarUrl);
                if (fileId != null) {
                    fileService.deleteFile(fileId);
                    log.info("头像文件已删除: userId={}, fileId={}, url={}", userId, fileId, avatarUrl);
                } else {
                    log.warn("无法从URL解析文件ID，跳过删除: {}", avatarUrl);
                }
            } catch (Exception e) {
                log.warn("删除头像文件失败: userId={}, avatarUrl={}", userId, avatarUrl, e);
            }
            
            // 清空用户表的avatar字段
            userService.updateAvatar(userId, null);
            log.info("用户删除头像成功: userId={}", userId);
        } else {
            log.info("用户没有头像，无需删除：userId={}", userId);
        }
        
        return ApiResult.success();
    }
}
