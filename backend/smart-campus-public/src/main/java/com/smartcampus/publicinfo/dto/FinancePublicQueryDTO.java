package com.smartcampus.publicinfo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 财务公开查询DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "财务公开查询条件")
public class FinancePublicQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "财务年度")
    private Integer year;

    @Schema(description = "类型: 预算公开/决算公开/收费标准/其他")
    private String type;

    @Schema(description = "标题（模糊查询）")
    private String title;
}
