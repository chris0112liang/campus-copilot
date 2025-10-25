package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 清退VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClearanceVO {

    /**
     * 离校申请ID
     */
    private Long checkoutId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 姓名
     */
    private String studentName;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 毕业年份
     */
    private Integer graduationYear;

    /**
     * 部门代码
     */
    private String deptCode;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 清退状态
     */
    private String status;

    /**
     * 清退时间
     */
    private String time;

    /**
     * 备注/原因
     */
    private String reason;
}
