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
import java.time.LocalDateTime;

/**
 * 学费标准实体类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@TableName("edu_tuition_standard")
public class TuitionStandard implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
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
     * 计算公式: tuitionFee + accommodationFee + bookFee + insuranceFee + otherFee
     */
    private BigDecimal totalFee;

    /**
     * 学期（1-第一学期，2-第二学期）
     * 用于区分每学年的不同学期收费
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
