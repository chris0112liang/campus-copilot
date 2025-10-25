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
 * 财务公开实体类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("finance_public")
public class FinancePublic extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 财务年度
     */
    private Integer year;

    /**
     * 公开类型: 预算公开/决算公开/收费标准/其他
     */
    private String type;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容说明（富文本）
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 总收入（万元）
     */
    private BigDecimal totalIncome;

    /**
     * 总支出（万元）
     */
    private BigDecimal totalExpenditure;

    /**
     * 财政拨款（万元）
     */
    private BigDecimal fiscalAllocation;

    /**
     * 学费收入（万元）
     */
    private BigDecimal tuitionIncome;

    /**
     * 其他收入（万元）
     */
    private BigDecimal otherIncome;

    /**
     * 收费类别: 学费/住宿费/教材费
     */
    private String feeCategory;

    /**
     * 收费标准描述
     */
    private String feeStandard;

    /**
     * 收费金额
     */
    private BigDecimal feeAmount;

    /**
     * 收费单位: 元/学年、元/学期
     */
    private String feeUnit;

    /**
     * 附件URL（如预算表PDF）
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
