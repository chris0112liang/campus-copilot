package com.smartcampus.publicinfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 公开文件实体类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("public_document")
public class PublicDocument extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 文件标题
     */
    private String title;

    /**
     * 文件类别: 政策文件/规章制度/年度报告
     */
    private String category;

    /**
     * 文件摘要
     */
    private String summary;

    /**
     * 文件下载URL
     */
    private String fileUrl;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型: PDF/DOC/DOCX
     */
    private String fileType;

    /**
     * 发布日期
     */
    private LocalDate publishDate;

    /**
     * 发布年份
     */
    private Integer publishYear;

    /**
     * 发布部门
     */
    private String publishDept;

    /**
     * 浏览次数
     */
    private Integer views;

    /**
     * 下载次数
     */
    private Integer downloads;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否置顶
     */
    private Boolean isTop;

    /**
     * 状态: draft/published/withdrawn
     */
    private String status;
}
