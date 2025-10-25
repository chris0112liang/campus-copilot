package com.smartcampus.publicinfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 招生信息实体类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recruitment_info")
public class RecruitmentInfo extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 招生年份
     */
    private Integer year;

    /**
     * 信息类别: 招生计划/招生章程/录取结果/咨询渠道
     */
    private String category;

    /**
     * 信息标题
     */
    private String title;

    /**
     * 信息内容（富文本）
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 省份（录取结果用）
     */
    private String province;

    /**
     * 专业（录取结果用）
     */
    private String major;

    /**
     * 录取类型: 普通批次/艺术类/体育类
     */
    private String admissionType;

    /**
     * 招生计划数
     */
    private Integer planCount;

    /**
     * 实际录取数
     */
    private Integer actualCount;

    /**
     * 最低分
     */
    private BigDecimal minScore;

    /**
     * 平均分
     */
    private BigDecimal avgScore;

    /**
     * 最高分
     */
    private BigDecimal maxScore;

    /**
     * 附件URL（如招生简章PDF）
     */
    private String fileUrl;

    /**
     * 发布日期
     */
    private LocalDate publishDate;

    /**
     * 浏览次数
     */
    private Integer views;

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
