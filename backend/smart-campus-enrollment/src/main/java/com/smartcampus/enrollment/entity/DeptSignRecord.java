package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 部门签到记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 记录各部门为新生签到的详细记录
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dept_sign_record")
public class DeptSignRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 报到流程ID
     */
    private Long processId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 部门代码
     */
    private String deptCode;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 操作员ID
     */
    private Long operatorId;

    /**
     * 操作员姓名
     */
    private String operatorName;

    /**
     * 签到时间
     */
    private LocalDateTime signTime;

    /**
     * 备注
     */
    private String remark;
}
