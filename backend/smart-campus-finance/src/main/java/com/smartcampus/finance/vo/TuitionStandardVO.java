package com.smartcampus.finance.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学费标准VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class TuitionStandardVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 年级（如：2024）
     */
    private Integer grade;

    /**
     * 学费（元/年）
     */
    private BigDecimal tuitionFee;

    /**
     * 住宿费（元/年）
     */
    private BigDecimal accommodationFee;

    /**
     * 书本费（元/年）
     */
    private BigDecimal bookFee;

    /**
     * 保险费（元/年）
     */
    private BigDecimal insuranceFee;

    /**
     * 其他费用（元/年）
     */
    private BigDecimal otherFee;

    /**
     * 总费用（元/年）
     */
    private BigDecimal totalFee;

    /**
     * 学期（1-第一学期，2-第二学期）
     */
    private Integer semester;

    /**
     * 学年（如：2024-2025）
     */
    private String academicYear;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
