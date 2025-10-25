package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 离校申请VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraduationCheckoutVO {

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
     * 状态
     */
    private String status;

    /**
     * 申请时间
     */
    private LocalDateTime applyTime;

    /**
     * 总部门数
     */
    private Integer totalDepts;

    /**
     * 已清退部门数
     */
    private Integer clearedDepts;

    /**
     * 进度百分比
     */
    private BigDecimal progress;

    /**
     * 是否已发放毕业证
     */
    private Boolean certificateIssued;

    /**
     * 部门清退列表
     */
    private List<DeptClearanceVO> deptClearances;

    /**
     * 部门清退VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeptClearanceVO {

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
}
