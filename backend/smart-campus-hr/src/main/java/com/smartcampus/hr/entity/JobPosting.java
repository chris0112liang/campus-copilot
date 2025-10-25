package com.smartcampus.hr.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 招聘职位实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hr_job_posting")
public class JobPosting extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 职位名称
     */
    private String jobTitle;

    /**
     * 部门ID
     */
    private Long departmentId;

    /**
     * 岗位ID
     */
    private Long positionId;

    /**
     * 职位描述
     */
    private String jobDescription;

    /**
     * 任职要求
     */
    private String requirements;

    /**
     * 招聘人数
     */
    private Integer headcount;

    /**
     * 薪资范围
     */
    private String salaryRange;

    /**
     * 发布状态（0-草稿，1-已发布，2-已关闭）
     */
    private Integer postingStatus;

    /**
     * 发布日期
     */
    private LocalDate postingDate;

    /**
     * 截止日期
     */
    private LocalDate closingDate;
}
