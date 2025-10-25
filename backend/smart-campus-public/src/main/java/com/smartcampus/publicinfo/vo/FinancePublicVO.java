package com.smartcampus.publicinfo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 财务公开VO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "财务公开信息")
public class FinancePublicVO {

    @Schema(description = "信息ID")
    private Long id;

    @Schema(description = "财务年度")
    private Integer year;

    @Schema(description = "公开类型")
    private String type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "总收入（万元）")
    private BigDecimal totalIncome;

    @Schema(description = "总支出（万元）")
    private BigDecimal totalExpenditure;

    @Schema(description = "财政拨款（万元）")
    private BigDecimal fiscalAllocation;

    @Schema(description = "学费收入（万元）")
    private BigDecimal tuitionIncome;

    @Schema(description = "其他收入（万元）")
    private BigDecimal otherIncome;

    @Schema(description = "收费类别")
    private String feeCategory;

    @Schema(description = "收费标准")
    private String feeStandard;

    @Schema(description = "收费金额")
    private BigDecimal feeAmount;

    @Schema(description = "收费单位")
    private String feeUnit;

    @Schema(description = "附件URL")
    private String fileUrl;

    @Schema(description = "发布日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate publishDate;

    @Schema(description = "浏览次数")
    private Integer views;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
