package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.CheckinStepStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 报到流程实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 表示学生报到流程，包括7个报到步骤的完成状态
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("checkin_process")
public class CheckinProcess extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 新生ID
     */
    private Long freshmanId;

    /**
     * 报到年份
     */
    private Integer checkinYear;

    /**
     * 状态：IN_PROGRESS-进行中/COMPLETED-已完成
     */
    private String status;

    // ============== 7个报到步骤 ==============

    /**
     * 财务缴费状态
     */
    private CheckinStepStatus financeStatus;

    /**
     * 财务签到时间
     */
    private LocalDateTime financeTime;

    /**
     * 宿舍分配状态
     */
    private CheckinStepStatus dormStatus;

    /**
     * 宿舍签到时间
     */
    private LocalDateTime dormTime;

    /**
     * 教务报到状态
     */
    private CheckinStepStatus educationStatus;

    /**
     * 教务签到时间
     */
    private LocalDateTime educationTime;

    /**
     * 图书馆开通状态
     */
    private CheckinStepStatus libraryStatus;

    /**
     * 图书馆签到时间
     */
    private LocalDateTime libraryTime;

    /**
     * 一卡通办理状态
     */
    private CheckinStepStatus cardStatus;

    /**
     * 一卡通签到时间
     */
    private LocalDateTime cardTime;

    /**
     * 照片采集状态
     */
    private CheckinStepStatus photoStatus;

    /**
     * 照片签到时间
     */
    private LocalDateTime photoTime;

    /**
     * 完成报到状态
     */
    private CheckinStepStatus completionStatus;

    /**
     * 完成报到时间
     */
    private LocalDateTime completionTime;

    // ============== 进度统计 ==============

    /**
     * 已完成步骤数
     */
    private Integer completedSteps;

    /**
     * 总步骤数
     */
    private Integer totalSteps;

    /**
     * 进度百分比
     */
    private BigDecimal progress;

    /**
     * 备注
     */
    private String remark;
}
