package com.smartcampus.card.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 导出查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 用于导出数据查询的数据传输对象
 */
@Data
@Schema(description = "导出查询DTO")

public class ExportQueryDTO {

    @Schema(description = "导出类型：CARD-卡片，TRANSACTION-交易，RECHARGE-充值，ACCESS-门禁")
    private String exportType;

    @Schema(description = "卡片ID列表")
    private List<Long> cardIds;

    @Schema(description = "卡号列表")
    private List<String> cardNumbers;

    @Schema(description = "用户ID列表")
    private List<Long> userIds;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "卡片状态：NORMAL-正常，LOST-挂失，FROZEN-冻结，CANCELLED-注销")
    private String cardStatus;

    @Schema(description = "交易类型：CONSUME-消费，RECHARGE-充值，REFUND-退款")
    private String transactionType;

    @Schema(description = "商户类型：CANTEEN-食堂，STORE-超市，PRINT-打印，LAUNDRY-洗衣")
    private String merchantType;

    @Schema(description = "商户ID")
    private Long merchantId;

    @Schema(description = "导出格式：EXCEL-Excel文件，CSV-CSV文件，PDF-PDF文件")
    private String exportFormat = "EXCEL";

    @Schema(description = "是否包含详细信息")
    private Boolean includeDetails = true;

    @Schema(description = "排序字段")
    private String sortField;

    @Schema(description = "排序方向：ASC-升序，DESC-降序")
    private String sortOrder = "DESC";
}