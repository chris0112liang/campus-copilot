package com.smartcampus.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 退费申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "退费申请DTO")
public class RefundRequestDTO {

    @NotNull(message = "学生ID不能为空")
    @Schema(description = "学生ID")
    private Long studentId;

    @NotBlank(message = "学生姓名不能为空")
    @Schema(description = "学生姓名")
    private String studentName;

    @NotBlank(message = "学号不能为空")
    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "账单ID（可选，如果指定则针对该账单退费）")
    private Long feeId;

    @NotNull(message = "退费原因不能为空")
    @Schema(description = "退费原因: 1-退学, 2-休学, 3-转学, 4-多缴费用, 5-奖学金抵扣, 99-其他")
    private Integer refundReason;

    @NotNull(message = "退费金额不能为空")
    @DecimalMin(value = "0.01", message = "退费金额必须大于0")
    @Schema(description = "退费金额（元）")
    private BigDecimal refundAmount;

    @Schema(description = "申请说明")
    private String applyRemark;

    @Schema(description = "预计退费日期")
    private LocalDate expectedRefundDate;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "开户行")
    private String bankName;

    @Schema(description = "账户名")
    private String accountName;
}
