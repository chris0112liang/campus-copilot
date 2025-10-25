package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 图书统计VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书馆藏统计信息
 */
@Data
@Schema(description = "图书统计信息")
public class BookStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "总图书种类数")
    private Integer totalBooks;

    @Schema(description = "总册数")
    private Integer totalCopies;

    @Schema(description = "可借数量")
    private Integer availableCopies;

    @Schema(description = "已借出数量")
    private Integer borrowedCopies;

    @Schema(description = "预约数量")
    private Integer reservedCopies;

    @Schema(description = "损坏数量")
    private Integer damagedCopies;

    @Schema(description = "丢失数量")
    private Integer lostCopies;

    @Schema(description = "今日新增图书")
    private Integer todayNewBooks;

    @Schema(description = "本月新增图书")
    private Integer monthlyNewBooks;

    @Schema(description = "图书总价值")
    private BigDecimal totalValue;

    @Schema(description = "分类数量")
    private Integer categoryCount;

    @Schema(description = "出版社数量")
    private Integer publisherCount;

    @Schema(description = "平均评分")
    private BigDecimal averageRating;

    @Schema(description = "总浏览次数")
    private Long totalViewCount;

    @Schema(description = "总借阅次数")
    private Long totalBorrowCount;

    @Schema(description = "借阅率")
    private BigDecimal borrowRate;
}
