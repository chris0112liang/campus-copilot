package com.smartcampus.publicinfo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 公开文件VO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "公开文件信息")
public class PublicDocumentVO {

    @Schema(description = "文件ID")
    private Long id;

    @Schema(description = "文件标题")
    private String title;

    @Schema(description = "文件类别")
    private String category;

    @Schema(description = "文件摘要")
    private String summary;

    @Schema(description = "文件URL")
    private String fileUrl;

    @Schema(description = "文件名")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "文件类型")
    private String fileType;

    @Schema(description = "发布日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate;

    @Schema(description = "发布年份")
    private Integer publishYear;

    @Schema(description = "发布部门")
    private String publishDept;

    @Schema(description = "浏览次数")
    private Integer views;

    @Schema(description = "下载次数")
    private Integer downloads;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
