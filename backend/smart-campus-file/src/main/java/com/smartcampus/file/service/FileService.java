package com.smartcampus.file.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.file.domain.FileInfo;
import com.smartcampus.file.dto.FileInfoVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
public interface FileService {

    /**
     * 上传文件
     *
     * @param file         文件
     * @param businessType 业务类型
     * @param businessId   业务ID
     * @return 文件信息
     */
    FileInfo uploadFile(MultipartFile file, String businessType, Long businessId);

    /**
     * 批量上传文件
     *
     * @param files        文件列表
     * @param businessType 业务类型
     * @param businessId   业务ID
     * @return 文件信息列表
     */
    List<FileInfo> uploadFiles(List<MultipartFile> files, String businessType, Long businessId);

    /**
     * 下载文件
     *
     * @param fileId 文件ID
     * @return 文件字节流
     */
    byte[] downloadFile(Long fileId);

    /**
     * 删除文件
     *
     * @param fileId 文件ID
     */
    void deleteFile(Long fileId);

    /**
     * 批量删除文件
     *
     * @param fileIds 文件ID列表
     */
    void deleteFiles(List<Long> fileIds);

    /**
     * 获取文件访问URL
     *
     * @param fileId 文件ID
     * @return 访问URL
     */
    String getFileUrl(Long fileId);

    /**
     * 获取文件详情（VO对象）
     *
     * @param fileId 文件ID
     * @return 文件信息VO
     */
    FileInfoVO getFileInfo(Long fileId);

    /**
     * 获取文件信息实体
     *
     * @param fileId 文件ID
     * @return 文件信息实体
     */
    FileInfo getFileInfoEntity(Long fileId);

    /**
     * 分页查询文件列表
     *
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @param businessType 业务类型（可选）
     * @return 文件列表
     */
    Page<FileInfoVO> pageFiles(Integer pageNum, Integer pageSize, String businessType);

    /**
     * 根据业务查询文件列表
     *
     * @param businessType 业务类型
     * @param businessId   业务ID
     * @return 文件列表
     */
    List<FileInfoVO> listByBusiness(String businessType, Long businessId);
    /**
     * 从文件URL中解析文件ID
     *
     * @param fileUrl 文件访问URL
     * @return 文件ID，解析失败返回null
     */
    Long getFileIdFromUrl(String fileUrl);

}
