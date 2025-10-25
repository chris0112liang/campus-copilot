package com.smartcampus.file.service;

import com.smartcampus.file.domain.FileInfo;

/**
 * 文件权限服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 文件访问权限控制逻辑
 */
public interface FilePermissionService {

    /**
     * 检查用户是否有权限下载文件
     *
     * @param userId   用户ID
     * @param fileInfo 文件信息
     * @return true-有权限，false-无权限
     */
    boolean canDownload(Long userId, FileInfo fileInfo);

    /**
     * 检查用户是否有权限删除文件
     *
     * @param userId   用户ID
     * @param fileInfo 文件信息
     * @return true-有权限，false-无权限
     */
    boolean canDelete(Long userId, FileInfo fileInfo);

    /**
     * 检查用户是否有权限查看文件详情
     *
     * @param userId   用户ID
     * @param fileInfo 文件信息
     * @return true-有权限，false-无权限
     */
    boolean canView(Long userId, FileInfo fileInfo);
}
