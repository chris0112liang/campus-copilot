package com.smartcampus.feedback.dto;

import lombok.Data;

/**
 * 纪检举报提交DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
public class SupervisionReportSubmitDTO {

    /** 举报内容 */
    private String content;

    /** 类别（违纪/违法/其他） */
    private String category;

    /** 证据文件URL（逗号分隔） */
    private String evidenceUrls;

    /** 是否匿名（默认匿名） */
    private Boolean isAnonymous;
}
