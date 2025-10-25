package com.smartcampus.file.service.impl;

import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.common.core.constant.RoleConstants;
import com.smartcampus.file.service.FilePermissionService;
import com.smartcampus.system.service.UserRoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件权限服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 文件访问权限控制逻辑实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FilePermissionServiceImpl implements FilePermissionService {

    private final UserRoleService userRoleService;

    @Override
    public boolean canDownload(Long userId, FileInfo fileInfo) {
        if (userId == null || fileInfo == null) {
            return false;
        }

        // 权限规则：
        // 1. 管理员可以下载所有文件
        if (isAdmin(userId)) {
            log.debug("管理员用户，允许下载：userId={}, fileId={}", userId, fileInfo.getId());
            return true;
        }

        // 2. 文件上传者可以下载自己的文件
        if (isOwner(userId, fileInfo)) {
            log.debug("文件所有者，允许下载：userId={}, fileId={}", userId, fileInfo.getId());
            return true;
        }

        // 3. 根据业务类型判断
        String businessType = fileInfo.getBusinessType();
        
        if ("AVATAR".equals(businessType)) {
            // 头像：所有用户可以查看
            return true;
        }
        
        if ("REPAIR".equals(businessType)) {
            // 报修图片：管理员和宿管可以查看，学生只能查看自己的
            return isOwner(userId, fileInfo) || hasAdminOrDormRole(userId);
        }
        
        if ("HOMEWORK".equals(businessType)) {
            // 作业：教师和学生本人可以查看
            return isOwner(userId, fileInfo) || isTeacher(userId);
        }
        
        if ("DOCUMENT".equals(businessType)) {
            // 文档：所有登录用户可以查看
            return true;
        }

        // 默认：只有所有者和管理员可以下载
        log.warn("未知业务类型，拒绝下载：userId={}, fileId={}, businessType={}", 
                userId, fileInfo.getId(), businessType);
        return false;
    }

    @Override
    public boolean canDelete(Long userId, FileInfo fileInfo) {
        if (userId == null || fileInfo == null) {
            return false;
        }

        // 权限规则：
        // 1. 管理员可以删除所有文件
        if (isAdmin(userId)) {
            return true;
        }

        // 2. 文件上传者可以删除自己的文件
        if (isOwner(userId, fileInfo)) {
            return true;
        }

        // 3. 宿管可以删除报修图片
        if ("REPAIR".equals(fileInfo.getBusinessType()) && isDormManager(userId)) {
            return true;
        }

        return false;
    }

    @Override
    public boolean canView(Long userId, FileInfo fileInfo) {
        // 查看权限与下载权限相同
        return canDownload(userId, fileInfo);
    }

    /**
     * 判断用户是否为管理员
     */
    private boolean isAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        
        // 获取用户的所有角色ID
        List<Long> roleIds = userRoleService.getUserRoleIds(userId);
        
        // 使用RoleConstants统一管理角色ID
        
        return roleIds.contains(RoleConstants.ROLE_ID_SUPER_ADMIN);
    }

    /**
     * 判断用户是否为教师
     */
    private boolean isTeacher(Long userId) {
        if (userId == null) {
            return false;
        }
        
        List<Long> roleIds = userRoleService.getUserRoleIds(userId);
        
        // 使用RoleConstants统一管理角色ID
        return roleIds.contains(RoleConstants.ROLE_ID_TEACHER);
    }

    /**
     * 判断用户是否为宿管
     */
    private boolean isDormManager(Long userId) {
        if (userId == null) {
            return false;
        }
        
        List<Long> roleIds = userRoleService.getUserRoleIds(userId);
        
        // 使用RoleConstants统一管理角色ID
        return roleIds.contains(RoleConstants.ROLE_ID_DORM_MANAGER);
    }

    /**
     * 判断用户是否为管理员或宿管
     */
    private boolean hasAdminOrDormRole(Long userId) {
        return isAdmin(userId) || isDormManager(userId);
    }

    /**
     * 判断用户是否为文件所有者
     */
    private boolean isOwner(Long userId, FileInfo fileInfo) {
        if (userId == null || fileInfo == null || fileInfo.getUploaderId() == null) {
            return false;
        }
        return userId.equals(fileInfo.getUploaderId());
    }
}
