package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 职位申请/简历实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_job_application")
public class JobApplication extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 职位ID
     */
    private Long jobPostingId;

    /**
     * 应聘者姓名
     */
    private String applicantName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 简历附件URL
     */
    private String resumeUrl;

    /**
     * 申请日期
     */
    private LocalDate applicationDate;

    /**
     * 筛选状态（0-待筛选，1-已筛选，2-面试中，3-已录用，4-已拒绝）
     */
    private Integer screeningStatus;

    /**
     * 筛选备注
     */
    private String screeningComments;
}
