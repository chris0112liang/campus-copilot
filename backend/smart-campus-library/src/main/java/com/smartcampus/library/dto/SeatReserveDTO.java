package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 座位预约DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "座位预约请求参数")
public class SeatReserveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @NotNull(message = "座位ID不能为空")
    @Schema(description = "座位ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long seatId;

    @NotBlank(message = "预约日期不能为空")
    @Schema(description = "预约日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-10-12")
    private String reserveDate;

    @NotBlank(message = "开始时间不能为空")
    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "08:00")
    private String startTime;

    @NotBlank(message = "结束时间不能为空")
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "18:00")
    private String endTime;

    @Schema(description = "备注")
    private String remark;
}
