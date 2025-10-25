package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 社团信息更新DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团信息更新时的数据传输对象
 */
@Data
@Schema(description = "社团信息更新DTO")
public class ClubUpdateDTO {

    @Schema(description = "社团简介", example = "更新后的社团简介")
    private String description;

    @Schema(description = "社团Logo URL", example = "http://example.com/new-logo.png")
    private String logoUrl;

    @Schema(description = "指导老师ID", example = "1002")
    private Long advisorId;

    @Schema(description = "指导老师姓名", example = "王教授")
    private String advisorName;

    @Schema(description = "社长ID", example = "2002")
    private Long presidentId;

    @Schema(description = "社长姓名", example = "张三")
    private String presidentName;
}
