package com.smartcampus.file.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.file.config.FileConfig;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.dto.FileInfoVO;
import com.smartcampus.file.repository.FileInfoRepository;
import com.smartcampus.file.service.FileService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final FileInfoRepository fileInfoRepository;
    private final FileConfig fileConfig;
    private final com.smartcampus.file.service.FileDedupService fileDedupService;
    private final com.smartcampus.file.service.ImagePreviewService imagePreviewService;
    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfo uploadFile(MultipartFile file, String businessType, Long businessId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件不能为空");
        }

        // 1. 文件校验
        validateFile(file, businessType);

        // 2. 文件去重检查（秒传功能）
        try {
            String md5 = fileDedupService.calculateMD5(file);
            FileInfo existingFile = fileDedupService.findByMD5(md5);
            if (existingFile != null) {
                log.info("文件已存在，使用秒传：originalName={}, existingFileId={}", 
                        file.getOriginalFilename(), existingFile.getId());
                
                // 创建新的文件记录，但指向同一个物理文件
                FileInfo newFileInfo = new FileInfo();
                newFileInfo.setFileName(existingFile.getFileName());
                newFileInfo.setOriginalName(file.getOriginalFilename());
                newFileInfo.setFilePath(existingFile.getFilePath());
                newFileInfo.setFileSize(existingFile.getFileSize());
                newFileInfo.setFileType(existingFile.getFileType());
                newFileInfo.setFileExt(existingFile.getFileExt());
                newFileInfo.setFileMd5(md5);
                newFileInfo.setStorageType(existingFile.getStorageType());
                newFileInfo.setBusinessType(businessType);
                newFileInfo.setBusinessId(businessId);
                newFileInfo.setStatus(1);
                setUploaderInfo(newFileInfo);
                fileInfoRepository.insert(newFileInfo);
                return newFileInfo;
            }
            
            // 3. 图片自动压缩（如果是图片且大于2MB）
            MultipartFile processedFile = file;
            if (imagePreviewService.isImage(file.getContentType()) && file.getSize() > 2 * 1024 * 1024) {
                log.info("图片大于2MB，自动压缩：originalName={}, originalSize={}", 
                        file.getOriginalFilename(), file.getSize());
                try {
                    processedFile = compressImageFile(file);
                } catch (IOException e) {
                    log.warn("图片压缩失败，将使用原图上传: {}", e.getMessage());
                }
            }
            
            file = processedFile; // 使用压缩后的文件
        } catch (Exception e) {
            log.warn("文件去重检查失败，继续正常上传：{}", e.getMessage());
        }

        // 原有的上传逻辑...

        // 4. 生成文件名和路径
        String originalFilename = file.getOriginalFilename();
        String fileExt = FileUtil.extName(originalFilename);
        String fileName = IdUtil.simpleUUID() + "." + fileExt;
        String relativePath = buildFilePath(businessType, fileName);

        // 5. 保存文件到磁盘
        String fullPath = fileConfig.getStorage().getLocal().getBasePath() + File.separator + relativePath;
        saveFileToDisk(file, fullPath);

        // 6. 计算文件MD5
        String md5 = null;
        try {
            md5 = fileDedupService.calculateMD5(file);
        } catch (Exception e) {
            log.warn("计算文件MD5失败：{}", e.getMessage());
        }

        // 7. 保存文件信息到数据库
        FileInfo fileInfo = new FileInfo();
        fileInfo.setFileName(fileName);
        fileInfo.setOriginalName(originalFilename);
        fileInfo.setFilePath(relativePath);
        fileInfo.setFileSize(file.getSize());
        fileInfo.setFileType(file.getContentType());
        fileInfo.setFileExt("." + fileExt);
        fileInfo.setFileMd5(md5);
        fileInfo.setStorageType(fileConfig.getStorage().getType().toUpperCase());
        fileInfo.setBusinessType(businessType);
        fileInfo.setBusinessId(businessId);
        fileInfo.setStatus(1);

        // 设置上传者信息
        setUploaderInfo(fileInfo);

        fileInfoRepository.insert(fileInfo);

        log.info("文件上传成功: {} -> {}", originalFilename, fileName);
        return fileInfo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<FileInfo> uploadFiles(List<MultipartFile> files, String businessType, Long businessId) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件列表不能为空");
        }

        List<FileInfo> result = new ArrayList<>();
        for (MultipartFile file : files) {
            FileInfo fileInfo = uploadFile(file, businessType, businessId);
            result.add(fileInfo);
        }
        return result;
    }

    @Override
    public byte[] downloadFile(Long fileId) {
        FileInfo fileInfo = fileInfoRepository.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在");
        }

        String fullPath = fileConfig.getStorage().getLocal().getBasePath() 
                + File.separator + fileInfo.getFilePath();
        
        try {
            return Files.readAllBytes(Paths.get(fullPath));
        } catch (IOException e) {
            log.error("文件读取失败: {}", fullPath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件读取失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long fileId) {
        FileInfo fileInfo = fileInfoRepository.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在");
        }

        // 1. 删除磁盘文件
        String fullPath = fileConfig.getStorage().getLocal().getBasePath() 
                + File.separator + fileInfo.getFilePath();
        File file = new File(fullPath);
        if (file.exists()) {
            if (!file.delete()) {
                log.warn("文件删除失败: {}", fullPath);
            }
        }

        // 2. 逻辑删除数据库记录
        fileInfoRepository.deleteById(fileId);

        log.info("文件删除成功: {}", fileInfo.getFileName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFiles(List<Long> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return;
        }
        fileIds.forEach(this::deleteFile);
    }

    @Override
    public String getFileUrl(Long fileId) {
        FileInfo fileInfo = fileInfoRepository.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在");
        }

        String urlPrefix = fileConfig.getStorage().getLocal().getUrlPrefix();
        return urlPrefix + "/" + fileId;
    }
    @Override
    public Long getFileIdFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            log.warn("文件URL为空，无法解析文件ID");
            return null;
        }

        try {
            // URL格式: http://localhost:8100/api/files/{fileId}
            // 提取最后一个"/"后面的内容作为文件ID
            String[] parts = fileUrl.split("/");
            if (parts.length > 0) {
                String idStr = parts[parts.length - 1];
                return Long.parseLong(idStr);
            }
        } catch (NumberFormatException e) {
            log.error("从URL解析文件ID失败: {}, 错误: {}", fileUrl, e.getMessage());
        }
        
        return null;
    }

    @Override
    public FileInfoVO getFileInfo(Long fileId) {
        FileInfo fileInfo = getFileInfoEntity(fileId);
        return convertToVO(fileInfo);
    }

    @Override
    public FileInfo getFileInfoEntity(Long fileId) {
        FileInfo fileInfo = fileInfoRepository.selectById(fileId);
        if (fileInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文件不存在");
        }
        return fileInfo;
    }

    @Override
    public Page<FileInfoVO> pageFiles(Integer pageNum, Integer pageSize, String businessType) {
        Page<FileInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (businessType != null && !businessType.isEmpty()) {
            wrapper.eq(FileInfo::getBusinessType, businessType);
        }
        
        wrapper.orderByDesc(FileInfo::getCreateTime);
        
        Page<FileInfo> resultPage = fileInfoRepository.selectPage(page, wrapper);
        
        Page<FileInfoVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<FileInfoVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public List<FileInfoVO> listByBusiness(String businessType, Long businessId) {
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileInfo::getBusinessType, businessType)
                .eq(FileInfo::getBusinessId, businessId)
                .orderByDesc(FileInfo::getCreateTime);
        
        List<FileInfo> list = fileInfoRepository.selectList(wrapper);
        return list.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 文件校验（增强版 - 集成FileSecurityUtil全面安全检查）
     *
     * @param file 上传的文件
     * @param businessType 业务类型（用于确定文件类别）
     * @throws BusinessException 当文件校验失败时抛出
     * @author BaSui
     * @date 2025-10-09
     */
    private void validateFile(MultipartFile file, String businessType) {
        // 1. 文件大小校验
        Long maxSize = fileConfig.getUpload().getMaxSize();
        if (file.getSize() > maxSize) {
            throw new BusinessException(ErrorCode.PARAM_ERROR,
                    "文件大小超过限制（" + (maxSize / 1024 / 1024) + "MB）");
        }

        // 2. 基础MIME类型校验（快速过滤）
        String contentType = file.getContentType();
        List<String> allowedTypes = fileConfig.getUpload().getAllowedTypes();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "不支持的文件类型");
        }

        // 3. FileSecurityUtil综合安全校验（文件名、扩展名、Magic Number、内容扫描）
        String category = determineFileCategory(businessType, contentType);
        if (!com.smartcampus.common.util.web.FileSecurityUtil.isFileSafe(file, category)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "文件安全校验失败，请检查文件类型和内容");
        }
    }

    /**
     * 根据业务类型和MIME类型确定文件类别（用于FileSecurityUtil白名单校验）
     *
     * @param businessType 业务类型（AVATAR/REPAIR/HOMEWORK/DOCUMENT等）
     * @param contentType MIME类型
     * @return 文件类别（image/document/video/audio）
     * @author BaSui
     * @date 2025-10-09
     */
    private String determineFileCategory(String businessType, String contentType) {
        // 方式1：根据业务类型判断
        if ("AVATAR".equals(businessType) || "REPAIR".equals(businessType)) {
            return "image";
        }
        if ("HOMEWORK".equals(businessType) || "DOCUMENT".equals(businessType)) {
            return "document";
        }

        // 方式2：根据MIME类型判断
        if (contentType != null) {
            if (contentType.startsWith("image/")) {
                return "image";
            }
            if (contentType.startsWith("video/")) {
                return "video";
            }
            if (contentType.startsWith("audio/")) {
                return "audio";
            }
            if (contentType.contains("pdf") || contentType.contains("word") ||
                contentType.contains("excel") || contentType.contains("powerpoint") ||
                contentType.contains("text")) {
                return "document";
            }
        }

        // 方式3：默认不限制类别（仅校验文件名和危险内容）
        return null;
    }

    /**
     * 构建文件路径（按日期分目录）
     */
    private String buildFilePath(String businessType, String fileName) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return businessType + File.separator + dateStr + File.separator + fileName;
    }

    /**
     * 保存文件到磁盘
     */
    private void saveFileToDisk(MultipartFile file, String fullPath) {
        try {
            Path path = Paths.get(fullPath);
            Files.createDirectories(path.getParent());
            file.transferTo(path.toFile());
        } catch (IOException e) {
            log.error("文件保存失败: {}", fullPath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件保存失败");
        }
    }

    /**
     * 转换为VO对象
     * 性能优化: 直接从FileInfo对象生成URL,避免重复查询数据库
     *
     * @param fileInfo 文件信息实体
     * @return 文件信息VO
     * @author BaSui
     * @date 2025-10-12
     */
    private FileInfoVO convertToVO(FileInfo fileInfo) {
        FileInfoVO vo = new FileInfoVO();
        BeanUtils.copyProperties(fileInfo, vo);
        // 性能优化: 直接从fileInfo对象生成URL,避免getFileUrl()重复查询数据库
        String urlPrefix = fileConfig.getStorage().getLocal().getUrlPrefix();
        vo.setFileUrl(urlPrefix + "/" + fileInfo.getId());
        return vo;
    }

    private MultipartFile compressImageFile(MultipartFile file) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Thumbnails.of(file.getInputStream())
                .scale(1.0)
                .outputQuality(0.5)
                .toOutputStream(outputStream);
        return new com.smartcampus.file.util.CustomMultipartFile(
                file.getName(),
                file.getOriginalFilename(),
                file.getContentType(),
                outputStream.toByteArray()
        );
    }

    /**
     * 设置上传者信息
     */
    private void setUploaderInfo(FileInfo fileInfo) {
        try {
            org.springframework.security.core.Authentication auth = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                String username = auth.getName();
                try {
                    Long userId = Long.parseLong(username);
                    fileInfo.setUploaderId(userId);
                    User user = userService.getUserById(userId);
                    if (user != null) {
                        fileInfo.setUploaderName(user.getRealName());
                    } else {
                        fileInfo.setUploaderName(username);
                    }
                } catch (NumberFormatException e) {
                    fileInfo.setUploaderName(username);
                }
            }
        } catch (Exception e) {
            log.warn("获取当前用户信息失败", e);
        }
    }
}
