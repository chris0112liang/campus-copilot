package com.smartcampus.file.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件信息VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class FileInfoVO {

    /**
     * 文件ID
     */
    private Long id;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（MIME）
     */
    private String fileType;

    /**
     * 文件扩展名
     */
    private String fileExt;

    /**
     * 文件访问URL
     */
    private String fileUrl;

    /**
     * 上传者姓名
     */
    private String uploaderName;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 上传时间
     */
    private LocalDateTime createTime;
}
