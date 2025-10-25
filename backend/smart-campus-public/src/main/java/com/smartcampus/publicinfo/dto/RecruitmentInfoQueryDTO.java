package com.smartcampus.publicinfo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 招生信息查询DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "招生信息查询条件")
public class RecruitmentInfoQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "招生年份")
    private Integer year;

    @Schema(description = "类别: 招生计划/招生章程/录取结果/咨询渠道")
    private String category;

    @Schema(description = "标题（模糊查询）")
    private String title;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "专业")
    private String major;
}
