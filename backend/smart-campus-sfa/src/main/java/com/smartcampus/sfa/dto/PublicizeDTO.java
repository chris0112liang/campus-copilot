package com.smartcampus.sfa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公示DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "公示DTO")
public class PublicizeDTO {

    @NotNull(message = "申请ID列表不能为空")
    @Schema(description = "申请ID列表（批量公示）")
    private List<Long> applicationIds;

    @NotNull(message = "公示开始时间不能为空")
    @Schema(description = "公示开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "公示结束时间不能为空")
    @Schema(description = "公示结束时间")
    private LocalDateTime endTime;

    @Schema(description = "公示说明")
    private String remark;
}
