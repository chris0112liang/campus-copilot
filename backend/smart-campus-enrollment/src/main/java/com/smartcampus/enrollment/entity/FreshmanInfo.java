package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.FreshmanStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 新生信息实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 表示新生基本信息，包括个人信息、录取信息、联系方式、到校信息等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("freshman_info")
public class FreshmanInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 性别 (0-女 1-男)
     */
    private Integer gender;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 高考准考证号
     */
    private String admissionTicketNo;

    /**
     * 录取年份
     */
    private Integer admissionYear;

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 照片URL
     */
    private String photoUrl;

    /**
     * 家庭地址
     */
    private String homeAddress;

    /**
     * 家长姓名
     */
    private String parentName;

    /**
     * 家长电话
     */
    private String parentPhone;

    /**
     * 家长关系
     */
    private String parentRelation;

    /**
     * 是否需要接站
     */
    private Boolean needPickup;

    /**
     * 到达车站
     */
    private String arrivalStation;

    /**
     * 到达日期
     */
    private LocalDate arrivalDate;

    /**
     * 到达时间
     */
    private LocalTime arrivalTime;

    /**
     * 是否已到校
     */
    private Boolean isArrived;

    /**
     * 实际到校时间
     */
    private LocalDateTime actualArrivalTime;

    /**
     * 状态
     */
    private FreshmanStatus status;

    /**
     * 审核人ID
     */
    private Long auditorId;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核意见
     */
    private String auditComment;

    /**
     * 备注
     */
    private String remark;
}
