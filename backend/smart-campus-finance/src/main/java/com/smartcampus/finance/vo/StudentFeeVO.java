package com.smartcampus.finance.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生缴费账单VO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class StudentFeeVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 账单编号
     */
    private String billNo;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 年级
     */
    private Integer grade;

    /**
     * 学年（如：2024-2025）
     */
    private String academicYear;

    /**
     * 学期（1-第一学期，2-第二学期）
     */
    private Integer semester;

    /**
     * 学期名称
     */
    private String semesterName;

    /**
     * 应缴学费（元）
     */
    private BigDecimal tuitionFee;

    /**
     * 应缴住宿费（元）
     */
    private BigDecimal accommodationFee;

    /**
     * 应缴书本费（元）
     */
    private BigDecimal bookFee;

    /**
     * 应缴保险费（元）
     */
    private BigDecimal insuranceFee;

    /**
     * 其他费用（元）
     */
    private BigDecimal otherFee;

    /**
     * 奖学金抵扣（元）
     */
    private BigDecimal scholarshipDeduction;

    /**
     * 助学金抵扣（元）
     */
    private BigDecimal grantDeduction;

    /**
     * 应缴总额（元）
     */
    private BigDecimal totalAmount;

    /**
     * 已缴金额（元）
     */
    private BigDecimal paidAmount;

    /**
     * 欠费金额（元）
     */
    private BigDecimal unpaidAmount;

    /**
     * 缴费状态（0-未缴费，1-部分缴费，2-已缴清）
     */
    private Integer paymentStatus;

    /**
     * 缴费状态名称
     */
    private String paymentStatusName;

    /**
     * 缴费截止日期
     */
    private LocalDate dueDate;

    /**
     * 是否逾期
     */
    private Boolean overdue;

    /**
     * 催缴次数
     */
    private Integer remindCount;

    /**
     * 最后催缴时间
     */
    private LocalDateTime lastRemindTime;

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
