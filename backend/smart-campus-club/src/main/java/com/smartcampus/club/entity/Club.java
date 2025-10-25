package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 社团信息实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团基本信息，包括名称、类型、级别、成员、状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("club")
public class Club extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 社团名称（唯一）
     */
    private String clubName;

    /**
     * 社团编号（唯一，格式：CS2025001）
     */
    private String clubCode;

    /**
     * 社团级别（1-校级，2-院级）
     *
     * @see com.smartcampus.club.enums.ClubLevel
     */
    private Integer clubLevel;

    /**
     * 社团类型（1-学术，2-文艺，3-体育，4-公益，5-创新创业）
     *
     * @see com.smartcampus.club.enums.ClubType
     */
    private Integer clubType;

    /**
     * 社团简介
     */
    private String description;

    /**
     * 社团Logo URL
     */
    private String logoUrl;

    /**
     * 指导老师ID
     */
    private Long advisorId;

    /**
     * 指导老师姓名
     */
    private String advisorName;

    /**
     * 社长ID
     */
    private Long presidentId;

    /**
     * 社长姓名
     */
    private String presidentName;

    /**
     * 成员数量
     */
    private Integer memberCount;

    /**
     * 状态（0-待审批，1-正常，2-年审中，3-已注销）
     *
     * @see com.smartcampus.club.enums.ClubStatus
     */
    private Integer status;

    /**
     * 成立日期
     */
    private LocalDateTime establishDate;

    /**
     * 年审日期
     */
    private LocalDateTime annualReviewDate;

    /**
     * 驳回原因（审批不通过/年审不通过时填写）
     */
    private String rejectReason;

    /**
     * 备注
     */
    private String remark;
}
