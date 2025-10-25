package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 罚款缴纳DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "罚款缴纳请求参数")
public class FinePayDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "支付方式不能为空")
    @Schema(description = "支付方式（ALIPAY-支付宝，WECHAT-微信，CARD-一卡通）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paymentMethod;

    @Schema(description = "支付凭证号")
    private String paymentVoucher;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "交易ID")
    private String transactionId;
}
