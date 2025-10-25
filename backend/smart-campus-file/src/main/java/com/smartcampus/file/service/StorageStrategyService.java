package com.smartcampus.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 存储策略服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 统一的存储策略接口，自动根据配置选择本地或OSS存储
 */
public interface StorageStrategyService {

    /**
     * 上传文件
     *
     * @param file     文件
     * @param fileName 文件名（相对路径）
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    String uploadFile(MultipartFile file, String fileName) throws IOException;

    /**
     * 上传文件（流式）
     *
     * @param inputStream 输入流
     * @param fileName    文件名（相对路径）
     * @param contentType 文件类型
     * @param size        文件大小
     * @return 文件访问URL
     * @throws IOException IO异常
     */
    String uploadFile(InputStream inputStream, String fileName, String contentType, long size) throws IOException;

    /**
     * 下载文件
     *
     * @param fileName 文件名（相对路径）
     * @return 文件字节数组
     * @throws IOException IO异常
     */
    byte[] downloadFile(String fileName) throws IOException;

    /**
     * 删除文件
     *
     * @param fileName 文件名（相对路径）
     * @return 是否删除成功
     */
    boolean deleteFile(String fileName);

    /**
     * 检查文件是否存在
     *
     * @param fileName 文件名（相对路径）
     * @return true-存在，false-不存在
     */
    boolean doesFileExist(String fileName);

    /**
     * 获取文件访问URL
     *
     * @param fileName 文件名（相对路径）
     * @return 文件访问URL
     */
    String getFileUrl(String fileName);

    /**
     * 获取当前存储类型
     *
     * @return 存储类型（LOCAL/OSS）
     */
    String getStorageType();
}
