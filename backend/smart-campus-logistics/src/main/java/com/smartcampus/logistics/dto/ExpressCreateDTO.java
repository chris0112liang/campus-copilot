package com.smartcampus.logistics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 快递创建DTO
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Schema(description = "快递创建DTO")
public class ExpressCreateDTO {

    @Schema(description = "快递单号")
    @NotBlank(message = "快递单号不能为空")
    private String trackingNo;

    @Schema(description = "快递公司")
    @NotBlank(message = "快递公司不能为空")
    private String courier;

    @Schema(description = "收件人ID")
    @NotNull(message = "收件人ID不能为空")
    private Long recipientId;

    @Schema(description = "收件人姓名")
    @NotBlank(message = "收件人姓名不能为空")
    private String recipientName;

    @Schema(description = "收件人电话")
    @NotBlank(message = "收件人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String recipientPhone;

    @Schema(description = "备注")
    private String remark;
}
