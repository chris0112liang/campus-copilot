package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 违纪处理DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "违纪处理DTO")
public class ViolationHandleDTO {

    @Schema(description = "处理状态（0-待处理，1-已处理，2-已撤销）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "处理说明")
    private String handleNote;

    @Schema(description = "处理人ID")
    private Long handlerId;

    @Schema(description = "处理人姓名")
    private String handlerName;
}
