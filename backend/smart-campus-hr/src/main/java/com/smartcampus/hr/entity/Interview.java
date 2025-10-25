package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 面试记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_interview")
public class Interview extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 申请ID
     */
    private Long applicationId;

    /**
     * 面试轮次
     */
    private Integer interviewRound;

    /**
     * 面试类型（0-初试，1-复试，2-终试）
     */
    private Integer interviewType;

    /**
     * 面试时间
     */
    private LocalDateTime interviewDate;

    /**
     * 面试地点
     */
    private String interviewLocation;

    /**
     * 面试官
     */
    private String interviewer;

    /**
     * 面试得分
     */
    private BigDecimal interviewScore;

    /**
     * 面试评价
     */
    private String interviewComments;

    /**
     * 状态（0-待面试，1-已完成）
     */
    private Integer interviewStatus;

    /**
     * 结果（0-待定，1-通过，2-不通过）
     */
    private Integer interviewResult;
}
