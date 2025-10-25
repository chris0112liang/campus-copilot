package com.smartcampus.file.service.impl;

import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.service.OSSStorageService;
import com.smartcampus.file.service.StorageStrategyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 存储策略服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 根据配置自动选择本地存储或OSS存储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StorageStrategyServiceImpl implements StorageStrategyService {

    private final FileConfig fileConfig;
    private final OSSStorageService ossStorageService;

    @Override
    public String uploadFile(MultipartFile file, String fileName) throws IOException {
        if (isOSSStorage()) {
            log.debug("使用OSS存储上传文件：{}", fileName);
            return ossStorageService.uploadFile(file, fileName);
        } else {
            log.debug("使用本地存储上传文件：{}", fileName);
            return uploadToLocal(file, fileName);
        }
    }

    @Override
    public String uploadFile(InputStream inputStream, String fileName, String contentType, long size) throws IOException {
        if (isOSSStorage()) {
            log.debug("使用OSS存储上传文件（流式）：{}", fileName);
            return ossStorageService.uploadFile(inputStream, fileName, contentType, size);
        } else {
            log.debug("使用本地存储上传文件（流式）：{}", fileName);
            return uploadToLocal(inputStream, fileName);
        }
    }

    @Override
    public byte[] downloadFile(String fileName) throws IOException {
        if (isOSSStorage()) {
            log.debug("从OSS下载文件：{}", fileName);
            return ossStorageService.downloadFile(fileName);
        } else {
            log.debug("从本地下载文件：{}", fileName);
            return downloadFromLocal(fileName);
        }
    }

    @Override
    public boolean deleteFile(String fileName) {
        if (isOSSStorage()) {
            log.debug("从OSS删除文件：{}", fileName);
            return ossStorageService.deleteFile(fileName);
        } else {
            log.debug("从本地删除文件：{}", fileName);
            return deleteFromLocal(fileName);
        }
    }

    @Override
    public boolean doesFileExist(String fileName) {
        if (isOSSStorage()) {
            return ossStorageService.doesFileExist(fileName);
        } else {
            String fullPath = getLocalFullPath(fileName);
            return new File(fullPath).exists();
        }
    }

    @Override
    public String getFileUrl(String fileName) {
        if (isOSSStorage()) {
            return ossStorageService.getFileUrl(fileName);
        } else {
            return fileConfig.getStorage().getLocal().getUrlPrefix() + "/" + fileName;
        }
    }

    @Override
    public String getStorageType() {
        return fileConfig.getStorage().getType().toUpperCase();
    }

    /**
     * 判断是否使用OSS存储
     */
    private boolean isOSSStorage() {
        return "oss".equalsIgnoreCase(fileConfig.getStorage().getType());
    }

    /**
     * 上传文件到本地
     */
    private String uploadToLocal(MultipartFile file, String fileName) throws IOException {
        String fullPath = getLocalFullPath(fileName);
        Path path = Paths.get(fullPath);
        Files.createDirectories(path.getParent());
        file.transferTo(path.toFile());
        return getFileUrl(fileName);
    }

    /**
     * 上传文件到本地（流式）
     */
    private String uploadToLocal(InputStream inputStream, String fileName) throws IOException {
        String fullPath = getLocalFullPath(fileName);
        Path path = Paths.get(fullPath);
        Files.createDirectories(path.getParent());
        Files.copy(inputStream, path);
        return getFileUrl(fileName);
    }

    /**
     * 从本地下载文件
     */
    private byte[] downloadFromLocal(String fileName) throws IOException {
        String fullPath = getLocalFullPath(fileName);
        return Files.readAllBytes(Paths.get(fullPath));
    }

    /**
     * 从本地删除文件
     */
    private boolean deleteFromLocal(String fileName) {
        String fullPath = getLocalFullPath(fileName);
        File file = new File(fullPath);
        if (file.exists()) {
            return file.delete();
        }
        return true;
    }

    /**
     * 获取本地存储完整路径
     */
    private String getLocalFullPath(String fileName) {
        return fileConfig.getStorage().getLocal().getBasePath() + File.separator + fileName;
    }
}
