package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书展示对象
 */
@Data
@Schema(description = "图书信息")
public class BookVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "图书ID")
    private Long id;

    @Schema(description = "ISBN编号")
    private String isbn;

    @Schema(description = "书名")
    private String title;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "出版社")
    private String publisher;

    @Schema(description = "出版日期")
    private LocalDate publishDate;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "书架位置")
    private String location;

    @Schema(description = "总册数")
    private Integer totalCount;

    @Schema(description = "可借册数")
    private Integer availableCount;

    @Schema(description = "已借出数")
    private Integer borrowedCount;

    @Schema(description = "预约数")
    private Integer reservedCount;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "页数")
    private Integer pages;

    @Schema(description = "语言")
    private String language;

    @Schema(description = "封面图片URL")
    private String coverUrl;

    @Schema(description = "简介")
    private String description;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "借阅次数")
    private Integer borrowCount;

    @Schema(description = "评分")
    private BigDecimal rating;

    @Schema(description = "是否可借")
    private Boolean canBorrow;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
