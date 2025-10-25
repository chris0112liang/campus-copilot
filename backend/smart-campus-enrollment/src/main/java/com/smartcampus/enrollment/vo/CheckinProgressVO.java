package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 报到进度VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinProgressVO {

    /**
     * 报到流程ID
     */
    private Long processId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 报到年份
     */
    private Integer checkinYear;

    /**
     * 总步骤数
     */
    private Integer totalSteps;

    /**
     * 已完成步骤数
     */
    private Integer completedSteps;

    /**
     * 进度百分比
     */
    private BigDecimal progress;

    /**
     * 状态
     */
    private String status;

    /**
     * 下一步待办
     */
    private String nextStep;

    /**
     * 报到步骤列表
     */
    private List<CheckinStepVO> steps;

    /**
     * 报到步骤VO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CheckinStepVO {

        /**
         * 步骤名称
         */
        private String name;

        /**
         * 步骤代码
         */
        private String code;

        /**
         * 步骤顺序
         */
        private Integer order;

        /**
         * 状态
         */
        private String status;

        /**
         * 完成时间
         */
        private String time;

        /**
         * 备注
         */
        private String remark;
    }
}
