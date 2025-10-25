package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书更新DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 更新图书请求参数
 */
@Data
@Schema(description = "图书更新请求参数")
public class BookUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ISBN编号", example = "978-7-111-12345-6")
    private String isbn;

    @Schema(description = "书名", example = "Java编程思想")
    private String title;

    @Schema(description = "作者", example = "Bruce Eckel")
    private String author;

    @Schema(description = "出版社", example = "机械工业出版社")
    private String publisher;

    @Schema(description = "出版日期", example = "2024-01-01")
    private LocalDate publishDate;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "计算机科学")
    private String categoryName;

    @Schema(description = "书架位置", example = "A区-3层-12架-B面")
    private String location;

    @Schema(description = "总册数", example = "5")
    private Integer totalCount;

    @Schema(description = "价格", example = "89.00")
    private BigDecimal price;

    @Schema(description = "页数", example = "880")
    private Integer pages;

    @Schema(description = "语言", example = "zh_CN")
    private String language;

    @Schema(description = "封面图片URL", example = "/uploads/covers/book.jpg")
    private String coverUrl;

    @Schema(description = "简介", example = "本书是Java语言的经典教材...")
    private String description;

    @Schema(description = "关键词（逗号分隔）", example = "Java,编程,面向对象")
    private String keywords;

    @Schema(description = "状态", example = "AVAILABLE")
    private String status;
}
