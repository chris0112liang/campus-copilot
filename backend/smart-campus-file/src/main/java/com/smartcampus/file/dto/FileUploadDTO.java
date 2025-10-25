package com.smartcampus.file.dto;

import lombok.Data;

/**
 * 文件上传DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class FileUploadDTO {

    /**
     * 业务类型（AVATAR/REPAIR/HOMEWORK/DOCUMENT）
     */
    private String businessType;

    /**
     * 业务ID
     */
    private Long businessId;
}
