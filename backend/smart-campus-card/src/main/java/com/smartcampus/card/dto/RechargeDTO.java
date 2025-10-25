package com.smartcampus.card.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 充值请求DTO
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Data
@Schema(description = "充值请求DTO")

public class RechargeDTO {

    @NotBlank(message = "卡号不能为空")
    @Schema(description = "卡号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2025001")
    private String cardNumber;

    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额必须大于0")
    @Schema(description = "充值金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "100.00")
    private BigDecimal amount;

    @Schema(description = "充值方式：CASH-现金，ONLINE-在线支付，BANK_TRANSFER-银行转账", example = "ONLINE")
    private String rechargeMethod = "CASH";

    @Schema(description = "充值渠道：WINDOW-窗口，APP-移动应用，WEB-网页，MACHINE-自助机", example = "WINDOW")
    private String channel = "WINDOW";

    @Schema(description = "支付方式：ALIPAY-支付宝，WECHAT-微信支付，BANK_CARD-银行卡", example = "ALIPAY")
    private String payMethod;

    @Schema(description = "支付流水号", example = "PAY202510120001")
    private String paymentNo;

    @Schema(description = "备注", example = "学生充值")
    private String remark;

    @Schema(description = "操作员ID", example = "1")
    private Long operatorId;

    @Schema(description = "操作员姓名", example = "张三")
    private String operatorName;
}
