package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 考试实体
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 表示考试安排信息，包括考试时间、考场、时长等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_exam")
public class Exam extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 考试名称
     */
    private String examName;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 考试类型（1-期中考试，2-期末考试，3-补考，4-重修考试）
     */
    private Integer examType;

    /**
     * 考试时间
     */
    private LocalDateTime examTime;

    /**
     * 考试时长（分钟）
     */
    private Integer duration;

    /**
     * 考场
     */
    private String examRoom;

    /**
     * 监考老师ID列表（JSON数组）
     */
    private String invigilators;

    /**
     * 考试状态（0-未开始，1-进行中，2-已结束，3-已取消）
     */
    private Integer status;

    /**
     * 所需设备（JSON数组，如 ["PROJECTOR", "SOUND_SYSTEM", "COMPUTER"]）
     * 用于智能排考时匹配合适的教室
     */
    private String requiredEquipment;

    /**
     * 是否需要特殊布置（0-否，1-是）
     */
    private Integer requiresSpecialSetup;

    /**
     * 备注
     */
    private String remark;
}
