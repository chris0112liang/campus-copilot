package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 培训计划实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_training_plan")
public class TrainingPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 培训名称
     */
    private String trainingName;

    /**
     * 培训类型（0-新员工入职，1-岗位技能，2-管理能力，3-其他）
     */
    private Integer trainingType;

    /**
     * 开始日期
     */
    private LocalDate trainingStartDate;

    /**
     * 结束日期
     */
    private LocalDate trainingEndDate;

    /**
     * 培训地点
     */
    private String trainingLocation;

    /**
     * 讲师
     */
    private String trainer;

    /**
     * 最大人数
     */
    private Integer maxParticipants;

    /**
     * 状态（0-计划中，1-报名中，2-进行中，3-已结束）
     */
    private Integer trainingStatus;

    /**
     * 备注
     */
    private String remark;
}
