package com.smartcampus.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学生缴费账单实体类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@TableName("edu_student_fee")
public class StudentFee implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账单编号（唯一）
     * 格式: BILL + 年月日 + 6位序号，如: BILL202410090000001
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
     * 学费标准ID（关联edu_tuition_standard）
     */
    private Long standardId;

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
     * 计算公式: tuitionFee + accommodationFee + bookFee + insuranceFee + otherFee - scholarshipDeduction - grantDeduction
     */
    private BigDecimal totalAmount;

    /**
     * 已缴金额（元）
     */
    private BigDecimal paidAmount;

    /**
     * 欠费金额（元）
     * 计算公式: totalAmount - paidAmount
     */
    private BigDecimal unpaidAmount;

    /**
     * 缴费状态（0-未缴费，1-部分缴费，2-已缴清）
     */
    private Integer paymentStatus;

    /**
     * 缴费截止日期
     */
    private LocalDate dueDate;

    /**
     * 首次催缴时间
     */
    private LocalDateTime firstRemindTime;

    /**
     * 最后催缴时间
     */
    private LocalDateTime lastRemindTime;

    /**
     * 催缴次数
     */
    private Integer remindCount;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除（0-未删除，1-已删除）
     */
    @TableLogic
    private Integer deleted;
}
