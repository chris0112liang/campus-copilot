package com.smartcampus.publicinfo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 常见问题查询DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "FAQ查询条件")
public class PublicFaqQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;

    @Schema(description = "类别: 招生/教学/生活/就业")
    private String category;

    @Schema(description = "关键词（问题或答案）")
    private String keyword;
}
