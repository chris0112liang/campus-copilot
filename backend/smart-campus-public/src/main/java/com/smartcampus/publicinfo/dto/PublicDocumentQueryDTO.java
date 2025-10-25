package com.smartcampus.publicinfo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 公开文件查询DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "公开文件查询条件")
public class PublicDocumentQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "标题（模糊查询）")
    private String title;

    @Schema(description = "类别: 政策文件/规章制度/年度报告")
    private String category;

    @Schema(description = "发布年份")
    private Integer publishYear;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "发布部门")
    private String publishDept;
}
