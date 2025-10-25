package com.smartcampus.card.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 门禁验证DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 用于门禁刷卡验证的数据传输对象
 */
@Data
@Schema(description = "门禁验证DTO")

public class AccessVerifyDTO {

    @Schema(description = "卡号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "卡号不能为空")
    private String cardNumber;

    @Schema(description = "门禁点ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "门禁点ID不能为空")
    private Long accessPointId;

    @Schema(description = "进出类型：IN-进入，OUT-离开", example = "IN")
    private String accessType = "IN";

    @Schema(description = "设备编号")
    private String deviceNo;

    @Schema(description = "体温（如有）")
    private Double temperature;

    @Schema(description = "人脸照片URL")
    private String photoUrl;

    @Schema(description = "验证方式：CARD-刷卡，FACE-人脸，FINGER-指纹")
    private String verifyMethod = "CARD";

    @Schema(description = "备注")
    private String remark;
}