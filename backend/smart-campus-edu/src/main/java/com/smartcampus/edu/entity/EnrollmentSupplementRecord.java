package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.edu.enums.SupplementStatus;
import com.smartcampus.edu.enums.SupplementType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 补退选记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理 - 补退选记录
 */
@Data
@TableName("enrollment_supplement_record")
public class EnrollmentSupplementRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称（展示用）
     */
    @TableField(exist = false)
    private String courseName;

    /**
     * 课程代码（展示用）
     */
    @TableField(exist = false)
    private String courseCode;

    /**
     * 学期
     */
    private String semester;

    /**
     * 类型（SUPPLEMENT-补选，WITHDRAWAL-退选）
     */
    private SupplementType type;

    /**
     * 申请理由
     */
    private String reason;

    /**
     * 状态（PENDING-待审批，APPROVED-已通过，REJECTED-已拒绝）
     */
    private SupplementStatus status;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批人ID
     */
    private Long approvalUserId;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
