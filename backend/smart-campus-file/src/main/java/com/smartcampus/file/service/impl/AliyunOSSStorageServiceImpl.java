package com.smartcampus.file.service.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.service.OSSStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Date;

/**
 * 阿里云OSS存储服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 基于阿里云OSS的对象存储实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "file.storage.type", havingValue = "oss")
public class AliyunOSSStorageServiceImpl implements OSSStorageService {

    private final FileConfig fileConfig;

    /**
     * 创建OSS客户端
     */
    private OSS createOSSClient() {
        FileConfig.Storage.Oss ossConfig = fileConfig.getStorage().getOss();
        return new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                ossConfig.getAccessKeyId(),
                ossConfig.getAccessKeySecret()
        );
    }

    @Override
    public String uploadFile(MultipartFile file, String fileName) throws IOException {
        return uploadFile(file.getInputStream(), fileName, file.getContentType(), file.getSize());
    }

    @Override
    public String uploadFile(InputStream inputStream, String fileName, String contentType, long size) throws IOException {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            String bucketName = fileConfig.getStorage().getOss().getBucket();

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentType(contentType);
            metadata.setContentLength(size);

            // 上传文件
            PutObjectResult result = ossClient.putObject(bucketName, fileName, inputStream, metadata);
            
            log.info("文件上传到OSS成功：bucket={}, fileName={}, etag={}", 
                    bucketName, fileName, result.getETag());

            // 返回文件访问URL
            return getFileUrl(fileName);
        } catch (Exception e) {
            log.error("文件上传到OSS失败：fileName={}", fileName, e);
            throw new IOException("文件上传失败：" + e.getMessage(), e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public byte[] downloadFile(String fileName) throws IOException {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            String bucketName = fileConfig.getStorage().getOss().getBucket();

            // 检查文件是否存在
            if (!ossClient.doesObjectExist(bucketName, fileName)) {
                throw new IOException("文件不存在：" + fileName);
            }

            // 下载文件
            OSSObject ossObject = ossClient.getObject(bucketName, fileName);
            InputStream inputStream = ossObject.getObjectContent();

            // 读取文件内容到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            log.info("文件从OSS下载成功：bucket={}, fileName={}", bucketName, fileName);
            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("文件从OSS下载失败：fileName={}", fileName, e);
            throw new IOException("文件下载失败：" + e.getMessage(), e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public boolean deleteFile(String fileName) {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            String bucketName = fileConfig.getStorage().getOss().getBucket();

            // 检查文件是否存在
            if (!ossClient.doesObjectExist(bucketName, fileName)) {
                log.warn("文件不存在，无需删除：fileName={}", fileName);
                return true;
            }

            // 删除文件
            ossClient.deleteObject(bucketName, fileName);
            
            log.info("文件从OSS删除成功：bucket={}, fileName={}", bucketName, fileName);
            return true;
        } catch (Exception e) {
            log.error("文件从OSS删除失败：fileName={}", fileName, e);
            return false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public boolean doesFileExist(String fileName) {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            String bucketName = fileConfig.getStorage().getOss().getBucket();
            return ossClient.doesObjectExist(bucketName, fileName);
        } catch (Exception e) {
            log.error("检查文件是否存在失败：fileName={}", fileName, e);
            return false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }

    @Override
    public String getFileUrl(String fileName) {
        FileConfig.Storage.Oss ossConfig = fileConfig.getStorage().getOss();
        String bucketName = ossConfig.getBucket();
        String endpoint = ossConfig.getEndpoint();
        
        // 构造公共访问URL
        // 格式：https://{bucket}.{endpoint}/{fileName}
        return String.format("https://%s.%s/%s", bucketName, endpoint, fileName);
    }

    @Override
    public String getPresignedUrl(String fileName, int expirationTime) {
        OSS ossClient = null;
        try {
            ossClient = createOSSClient();
            String bucketName = fileConfig.getStorage().getOss().getBucket();

            // 设置URL过期时间
            Date expiration = new Date(System.currentTimeMillis() + expirationTime * 1000L);
            
            // 生成预签名URL
            URL url = ossClient.generatePresignedUrl(bucketName, fileName, expiration);
            
            log.debug("生成临时访问URL：fileName={}, expirationTime={}s", fileName, expirationTime);
            return url.toString();
        } catch (Exception e) {
            log.error("生成临时访问URL失败：fileName={}", fileName, e);
            return getFileUrl(fileName); // 降级返回公共URL
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}
