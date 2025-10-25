package com.smartcampus.common.model.entity.base;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件信息实体类
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 存储上传文件的元数据信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("file_info")
public class FileInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 存储文件名（UUID生成，避免重名）
     */
    private String fileName;

    /**
     * 原始文件名（用户上传时的文件名）
     */
    private String originalName;

    /**
     * 文件存储路径
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（MIME类型，如image/jpeg）
     */
    private String fileType;

    /**
     * 文件扩展名（如.jpg、.png）
     */
    private String fileExt;

    /**
     * 存储类型（LOCAL-本地存储，OSS-对象存储）
     */
    private String storageType;

    /**
     * 上传者ID
     */
    private Long uploaderId;

    /**
     * 上传者姓名
     */
    private String uploaderName;

    /**
     * 业务类型（AVATAR-头像，REPAIR-报修图片，HOMEWORK-作业，DOCUMENT-文档）
     */
    private String businessType;

    /**
     * 关联业务ID
     */
    private Long businessId;

    /**
     * 文件状态（1-正常，0-已删除）
     */
    private Integer status;
}
