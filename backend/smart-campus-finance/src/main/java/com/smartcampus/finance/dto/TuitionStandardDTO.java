package com.smartcampus.finance.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 学费标准DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class TuitionStandardDTO implements Serializable {
    private static final long serialVersionUID = 1L;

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
     * 备注说明
     */
    private String remark;
}
