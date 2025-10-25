package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 宿舍卫生检查实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 宿舍卫生检查记录，包括检查日期、分数、照片、整改要求等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_hygiene_inspection")
public class DormHygieneInspection extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 检查日期
     */
    private LocalDate inspectionDate;

    /**
     * 检查分数（0-100）
     */
    private Integer score;

    /**
     * 检查员ID
     */
    private Long inspectorId;

    /**
     * 检查员姓名
     */
    private String inspectorName;

    /**
     * 照片URL（多个用逗号分隔）
     */
    private String photoUrls;

    /**
     * 问题描述
     */
    private String issueDescription;

    /**
     * 是否需要整改（0-否，1-是）
     */
    private Boolean rectificationRequired;

    /**
     * 整改期限
     */
    private LocalDate rectificationDeadline;

    /**
     * 整改状态（0-待整改，1-已整改，2-逾期未整改）
     */
    private Integer rectificationStatus;

    /**
     * 整改说明
     */
    private String rectificationNote;

    /**
     * 整改照片URL（多个用逗号分隔）
     */
    private String rectificationPhotoUrls;

    /**
     * 备注
     */
    private String remark;
}
