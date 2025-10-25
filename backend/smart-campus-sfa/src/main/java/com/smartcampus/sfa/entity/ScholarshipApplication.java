package com.smartcampus.sfa.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.sfa.enums.ApplicationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 奖学金申请实体类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("sfa_scholarship_application")
public class ScholarshipApplication {
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 奖学金ID
     */
    private Long scholarshipId;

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
     * 班级ID
     */
    private Long classId;

    /**
     * 班级名称
     */
    private String className;

    /**
     * 学年
     */
    private String academicYear;

    /**
     * 学期
     */
    private String semester;

    /**
     * 平均绩点
     */
    private BigDecimal gpa;

    /**
     * 综合测评分数
     */
    private BigDecimal evaluationScore;

    /**
     * 成绩排名
     */
    private Integer gradeRank;

    /**
     * 班级总人数
     */
    private Integer classTotalCount;

    /**
     * 申请理由
     */
    private String reason;

    /**
     * 证明材料（文件路径，逗号分隔）
     */
    private String attachments;

    /**
     * 申请状态
     */
    private ApplicationStatus status;

    /**
     * 初审人ID
     */
    private Long firstReviewerId;

    /**
     * 初审人姓名
     */
    private String firstReviewerName;

    /**
     * 初审意见
     */
    private String firstReviewComment;

    /**
     * 初审时间
     */
    private LocalDateTime firstReviewTime;

    /**
     * 复审人ID
     */
    private Long secondReviewerId;

    /**
     * 复审人姓名
     */
    private String secondReviewerName;

    /**
     * 复审意见
     */
    private String secondReviewComment;

    /**
     * 复审时间
     */
    private LocalDateTime secondReviewTime;

    /**
     * 公示开始时间
     */
    private LocalDateTime publicizeStartTime;

    /**
     * 公示结束时间
     */
    private LocalDateTime publicizeEndTime;

    /**
     * 发放时间
     */
    private LocalDateTime paidTime;

    /**
     * 发放金额
     */
    private BigDecimal paidAmount;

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
