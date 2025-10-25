package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.CheckoutStatus;
import com.smartcampus.enrollment.enums.ClearanceStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 离校申请实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 表示学生离校申请，包括各部门清退状态
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("graduation_checkout")
public class GraduationCheckout extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 姓名
     */
    private String studentName;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 毕业年份
     */
    private Integer graduationYear;

    /**
     * 状态
     */
    private CheckoutStatus status;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    // ============== 5个部门清退状态 ==============

    /**
     * 图书馆清退状态
     */
    private ClearanceStatus libraryClearance;

    /**
     * 图书馆清退时间
     */
    private LocalDateTime libraryTime;

    /**
     * 图书馆备注
     */
    private String libraryReason;

    /**
     * 财务清退状态
     */
    private ClearanceStatus financeClearance;

    /**
     * 财务清退时间
     */
    private LocalDateTime financeTime;

    /**
     * 财务备注
     */
    private String financeReason;

    /**
     * 宿舍清退状态
     */
    private ClearanceStatus dormClearance;

    /**
     * 宿舍清退时间
     */
    private LocalDateTime dormTime;

    /**
     * 宿舍备注
     */
    private String dormReason;

    /**
     * 教务清退状态
     */
    private ClearanceStatus educationClearance;

    /**
     * 教务清退时间
     */
    private LocalDateTime educationTime;

    /**
     * 教务备注
     */
    private String educationReason;

    /**
     * 学生处清退状态
     */
    private ClearanceStatus studentAffairsClearance;

    /**
     * 学生处清退时间
     */
    private LocalDateTime studentAffairsTime;

    /**
     * 学生处备注
     */
    private String studentAffairsReason;

    // ============== 毕业证发放 ==============

    /**
     * 是否已发放毕业证
     */
    private Boolean certificateIssued;

    /**
     * 发放毕业证时间
     */
    private LocalDateTime certificateTime;

    // ============== 进度统计 ==============

    /**
     * 已清退部门数
     */
    private Integer clearedDepts;

    /**
     * 总部门数
     */
    private Integer totalDepts;

    /**
     * 进度百分比
     */
    private BigDecimal progress;
}
