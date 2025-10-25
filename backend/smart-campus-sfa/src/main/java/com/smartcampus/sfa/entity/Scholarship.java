package com.smartcampus.sfa.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.sfa.enums.ScholarshipLevel;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 奖学金设置实体类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("sfa_scholarship")
public class Scholarship {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 奖学金名称
     */
    private String name;

    /**
     * 奖学金等级
     */
    private ScholarshipLevel level;

    /**
     * 奖学金金额（元）
     */
    private BigDecimal amount;

    /**
     * 学年
     */
    private String academicYear;

    /**
     * 学期
     */
    private String semester;

    /**
     * 评定条件说明
     */
    private String criteria;

    /**
     * 绩点要求
     */
    private BigDecimal gpaRequirement;

    /**
     * 综合测评分数要求
     */
    private BigDecimal evaluationRequirement;

    /**
     * 名额
     */
    private Integer quota;

    /**
     * 已使用名额
     */
    private Integer usedQuota;

    /**
     * 申请开始时间
     */
    private LocalDateTime applicationStartTime;

    /**
     * 申请截止时间
     */
    private LocalDateTime applicationEndTime;

    /**
     * 状态（启用/禁用）
     */
    private ScholarshipStatus status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人ID
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标志（0-未删除 1-已删除）
     */
    @TableLogic
    private Integer deleted;
}
