package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书创建DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 新增图书请求参数
 */
@Data
@Schema(description = "图书创建请求参数")
public class BookCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ISBN编号", example = "978-7-111-12345-6")
    private String isbn;

    @NotBlank(message = "书名不能为空")
    @Schema(description = "书名", requiredMode = Schema.RequiredMode.REQUIRED, example = "Java编程思想")
    private String title;

    @NotBlank(message = "作者不能为空")
    @Schema(description = "作者", requiredMode = Schema.RequiredMode.REQUIRED, example = "Bruce Eckel")
    private String author;

    @Schema(description = "出版社", example = "机械工业出版社")
    private String publisher;

    @Schema(description = "出版日期", example = "2024-01-01")
    private LocalDate publishDate;

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "计算机科学")
    private String categoryName;

    @NotBlank(message = "书架位置不能为空")
    @Schema(description = "书架位置", requiredMode = Schema.RequiredMode.REQUIRED, example = "A区-3层-12架-B面")
    private String location;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    @Schema(description = "总册数", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    private Integer totalCount;

    @Schema(description = "价格", example = "89.00")
    private BigDecimal price;

    @Schema(description = "页数", example = "880")
    private Integer pages;

    @Schema(description = "语言", example = "zh_CN")
    private String language = "zh_CN";

    @Schema(description = "封面图片URL", example = "/uploads/covers/book.jpg")
    private String coverUrl;

    @Schema(description = "简介", example = "本书是Java语言的经典教材...")
    private String description;

    @Schema(description = "关键词（逗号分隔）", example = "Java,编程,面向对象")
    private String keywords;

    @Schema(description = "初始状态", example = "AVAILABLE")
    private String status = "AVAILABLE";
}