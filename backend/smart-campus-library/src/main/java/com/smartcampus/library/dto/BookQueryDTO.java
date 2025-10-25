package com.smartcampus.library.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 图书查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书查询请求参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "图书查询参数")
public class BookQueryDTO extends PageQuery {

    @Schema(description = "关键词（书名/作者/ISBN）", example = "Java")
    private String keyword;

    @Schema(description = "ISBN编号", example = "978-7-111-12345-6")
    private String isbn;

    @Schema(description = "书名", example = "Java编程思想")
    private String title;

    @Schema(description = "作者", example = "Bruce Eckel")
    private String author;

    @Schema(description = "出版社", example = "机械工业出版社")
    private String publisher;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "状态", example = "AVAILABLE")
    private String status;

    @Schema(description = "书架位置", example = "A区-3层")
    private String location;

    @Schema(description = "语言", example = "zh_CN")
    private String language;

    @Schema(description = "出版开始日期", example = "2020-01-01")
    private LocalDate publishDateStart;

    @Schema(description = "出版结束日期", example = "2024-12-31")
    private LocalDate publishDateEnd;
}
