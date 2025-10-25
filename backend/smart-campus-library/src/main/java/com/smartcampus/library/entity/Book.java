package com.smartcampus.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.Version;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 图书信息实体
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书基本信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("library_book")
public class Book extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * ISBN编号
     */
    @TableField("isbn")
    private String isbn;

    /**
     * 书名
     */
    @TableField("title")
    private String title;

    /**
     * 作者
     */
    @TableField("author")
    private String author;

    /**
     * 出版社
     */
    @TableField("publisher")
    private String publisher;

    /**
     * 出版日期
     */
    @TableField("publish_date")
    private LocalDate publishDate;

    /**
     * 分类ID
     */
    @TableField("category_id")
    private Long categoryId;

    /**
     * 分类名称
     */
    @TableField("category_name")
    private String categoryName;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
     * 书架位置
     */
    @TableField("location")
    private String location;

    /**
     * 总册数
     */
    @TableField("total_count")
    private Integer totalCount;

    /**
     * 可借册数
     */
    @TableField("available_count")
    private Integer availableCount;

    /**
     * 已借出数
     */
    @TableField("borrowed_count")
    private Integer borrowedCount;

    /**
     * 预约数
     */
    @TableField("reserved_count")
    private Integer reservedCount;

    /**
     * 价格
     */
    @TableField("price")
    private BigDecimal price;

    /**
     * 页数
     */
    @TableField("pages")
    private Integer pages;

    /**
     * 语言
     */
    @TableField("language")
    private String language;

    /**
     * 封面图片URL
     */
    @TableField("cover_url")
    private String coverUrl;

    /**
     * 简介
     */
    @TableField("description")
    private String description;

    /**
     * 关键词
     */
    @TableField("keywords")
    private String keywords;

    /**
     * 状态（AVAILABLE-可用，UNAVAILABLE-不可用，DAMAGED-损坏，LOST-丢失）
     */
    @TableField("status")
    private String status;

    /**
     * 浏览次数
     */
    @TableField("view_count")
    private Integer viewCount;

    /**
     * 借阅次数
     */
    @TableField("borrow_count")
    private Integer borrowCount;

    /**
     * 评分（1-5分）
     */
    @TableField("rating")
    private BigDecimal rating;

    /**
     * 乐观锁版本
     */
    @Version
    @TableField("version")
    private Integer version;
}
