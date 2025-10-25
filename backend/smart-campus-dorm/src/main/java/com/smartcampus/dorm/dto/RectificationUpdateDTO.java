package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 整改状态更新DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "整改状态更新DTO")
public class RectificationUpdateDTO {

    @Schema(description = "整改状态（0-待整改，1-已整改，2-逾期未整改）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "整改说明")
    private String note;

    @Schema(description = "整改照片URL（多个用逗号分隔）")
    private String photoUrls;
}
