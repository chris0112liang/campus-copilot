package com.smartcampus.publicinfo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 常见问题VO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "常见问题")
public class PublicFaqVO {

    @Schema(description = "FAQ ID")
    private Long id;

    @Schema(description = "类别")
    private String category;

    @Schema(description = "问题")
    private String question;

    @Schema(description = "答案")
    private String answer;

    @Schema(description = "浏览次数")
    private Integer views;

    @Schema(description = "有帮助次数")
    private Integer helpfulCount;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
