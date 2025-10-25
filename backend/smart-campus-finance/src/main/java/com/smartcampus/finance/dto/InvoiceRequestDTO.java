package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发票申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "发票申请DTO")
public class InvoiceRequestDTO {

    @NotNull(message = "缴费记录ID不能为空")
    @Schema(description = "缴费记录ID")
    private Long paymentId;

    @NotNull(message = "发票类型不能为空")
    @Schema(description = "发票类型: 1-电子普通发票, 2-电子专用发票")
    private Integer invoiceType;

    @NotBlank(message = "开票抬头不能为空")
    @Schema(description = "开票抬头（单位名称或个人姓名）")
    private String title;

    @Schema(description = "纳税人识别号（专用发票必填）")
    private String taxNo;

    @Schema(description = "地址（专用发票选填）")
    private String address;

    @Schema(description = "电话（专用发票选填）")
    private String phone;

    @Schema(description = "开户银行（专用发票选填）")
    private String bankName;

    @Schema(description = "银行账号（专用发票选填）")
    private String bankAccount;

    @Schema(description = "备注")
    private String remark;
}
