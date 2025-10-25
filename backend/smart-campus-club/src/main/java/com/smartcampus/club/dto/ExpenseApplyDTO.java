package com.smartcampus.club.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 报销申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 提交报销申请时的数据传输对象
 */
@Data
@Schema(description = "报销申请DTO")
public class ExpenseApplyDTO {

    @NotNull(message = "社团ID不能为空")
    @Schema(description = "社团ID", example = "1")
    private Long clubId;

    @Schema(description = "活动ID（可选）", example = "1")
    private Long activityId;

    @NotBlank(message = "报销类型不能为空")
    @Schema(description = "报销类型", example = "活动经费")
    private String expenseType;

    @NotNull(message = "报销金额不能为空")
    @Schema(description = "报销金额", example = "500.00")
    private BigDecimal amount;

    @NotBlank(message = "报销说明不能为空")
    @Schema(description = "报销说明", example = "活动物料采购")
    private String description;

    @Schema(description = "发票图片URL（多个用逗号分隔）", example = "http://example.com/invoice1.jpg,http://example.com/invoice2.jpg")
    private String invoiceUrls;

    @NotNull(message = "申请人ID不能为空")
    @Schema(description = "申请人ID", example = "1001")
    private Long applicantId;

    @NotBlank(message = "申请人姓名不能为空")
    @Schema(description = "申请人姓名", example = "张三")
    private String applicantName;
}
