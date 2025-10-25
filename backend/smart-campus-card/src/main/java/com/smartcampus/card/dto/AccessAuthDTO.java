package com.smartcampus.card.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 门禁授权DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 门禁权限授权请求参数
 */
@Data
@Schema(description = "门禁授权请求参数")
public class AccessAuthDTO implements Serializable {


    @NotNull(message = "卡片ID不能为空")
    @Schema(description = "卡片ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long cardId;

    @Schema(description = "卡号", example = "2025001234")
    private String cardNo;

    @NotNull(message = "门禁点列表不能为空")
    @Schema(description = "门禁点ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> accessPointIds;

    @Schema(description = "生效时间", example = "2025-10-12T08:00:00")
    private LocalDateTime validFrom;

    @Schema(description = "失效时间", example = "2026-10-12T23:59:59")
    private LocalDateTime validTo;

    @Schema(description = "权限类型", example = "PERMANENT")
    private String authType = "PERMANENT";

    @Schema(description = "授权原因")
    private String reason;

    @Schema(description = "操作员ID")
    private Long operatorId;

    @Schema(description = "备注")
    private String remark;
}