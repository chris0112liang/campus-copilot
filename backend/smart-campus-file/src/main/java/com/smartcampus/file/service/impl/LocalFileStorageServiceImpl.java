package com.smartcampus.file.service.impl;

import com.smartcampus.file.service.OSSStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * 本地文件系统存储服务实现
 * 
 * <p>使用本地文件系统模拟OSS存储，适用于：</p>
 * <ul>
 *   <li>开发测试环境（不需要真实OSS配置）</li>
 *   <li>小规模部署（单机部署）</li>
 *   <li>对象存储服务的Fallback实现</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "file.storage.type", havingValue = "local", matchIfMissing = true)
public class LocalFileStorageServiceImpl implements OSSStorageService {

    private final String storageBasePath;
    private final String baseUrl;

    /**
     * 主构造器（Spring自动注入，生产环境使用）
     *
     * @param storageBasePath 存储基础路径（默认：./uploads）
     * @param baseUrl         文件访问基础URL（默认：http://localhost:8080/files/）
     */
    public LocalFileStorageServiceImpl(
            @Value("${file.storage.local.path:./uploads}") String storageBasePath,
            @Value("${file.storage.local.base-url:http://localhost:8080/files/}") String baseUrl) {
        this.storageBasePath = storageBasePath;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        
        // 确保存储目录存在
        try {
            Path storagePath = Paths.get(storageBasePath);
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
                log.info("创建本地存储目录：{}", storagePath.toAbsolutePath());
            }
        } catch (IOException e) {
            log.error("创建本地存储目录失败：{}", storageBasePath, e);
        }
    }

    @Override
    public String uploadFile(MultipartFile file, String fileName) throws IOException {
        return uploadFile(file.getInputStream(), fileName, file.getContentType(), file.getSize());
    }

    @Override
    public String uploadFile(InputStream inputStream, String fileName, String contentType, long size) throws IOException {
        try {
            // 1. 构建完整文件路径
            Path filePath = Paths.get(storageBasePath, fileName);
            
            // 2. 确保父目录存在
            Path parentDir = filePath.getParent();
            if (parentDir != null && !Files.exists(parentDir)) {
                Files.createDirectories(parentDir);
                log.debug("创建目录：{}", parentDir);
            }
            
            // 3. 写入文件
            Files.copy(inputStream, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            
            log.info("文件上传成功：fileName={}, size={}, contentType={}", 
                    fileName, size, contentType);
            
            // 4. 返回文件访问URL
            return getFileUrl(fileName);
            
        } catch (IOException e) {
            log.error("文件上传失败：fileName={}", fileName, e);
            throw new IOException("文件上传失败：" + e.getMessage(), e);
        }
    }

    @Override
    public byte[] downloadFile(String fileName) throws IOException {
        Path filePath = Paths.get(storageBasePath, fileName);
        
        // 检查文件是否存在
        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在：" + fileName);
        }
        
        try {
            byte[] content = Files.readAllBytes(filePath);
            log.debug("文件下载成功：fileName={}, size={}", fileName, content.length);
            return content;
        } catch (IOException e) {
            log.error("文件下载失败：fileName={}", fileName, e);
            throw new IOException("文件下载失败：" + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(storageBasePath, fileName);
            
            if (!Files.exists(filePath)) {
                log.warn("文件不存在，无法删除：{}", fileName);
                return false;
            }
            
            Files.delete(filePath);
            log.info("文件删除成功：{}", fileName);
            return true;
            
        } catch (IOException e) {
            log.error("文件删除失败：fileName={}", fileName, e);
            return false;
        }
    }

    @Override
    public boolean doesFileExist(String fileName) {
        Path filePath = Paths.get(storageBasePath, fileName);
        boolean exists = Files.exists(filePath);
        log.debug("检查文件存在性：fileName={}, exists={}", fileName, exists);
        return exists;
    }

    @Override
    public String getFileUrl(String fileName) {
        // 构建文件访问URL
        String url = baseUrl + fileName;
        log.debug("生成文件URL：fileName={}, url={}", fileName, url);
        return url;
    }

    @Override
    public String getPresignedUrl(String fileName, int expirationTime) {
        // 本地存储的临时URL实现：添加签名和过期时间参数
        long expiresAt = System.currentTimeMillis() + (expirationTime * 1000L);
        
        // 生成简单的签名（实际生产环境应使用更安全的签名算法）
        String signature = generateSignature(fileName, expiresAt);
        
        String presignedUrl = String.format("%s%s?expires=%d&signature=%s", 
                baseUrl, fileName, expiresAt, signature);
        
        log.debug("生成临时URL：fileName={}, expires={}, url={}", 
                fileName, expiresAt, presignedUrl);
        
        return presignedUrl;
    }

    /**
     * 生成文件访问签名
     * 
     * <p>使用SHA-256哈希算法生成签名，实际生产环境建议使用HMAC-SHA256</p>
     *
     * @param fileName  文件名
     * @param expiresAt 过期时间戳
     * @return 签名字符串
     */
    private String generateSignature(String fileName, long expiresAt) {
        try {
            String data = fileName + ":" + expiresAt;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes());
            return HexFormat.of().formatHex(hash).substring(0, 16); // 取前16个字符
        } catch (Exception e) {
            log.error("生成签名失败", e);
            return "invalid";
        }
    }
}
