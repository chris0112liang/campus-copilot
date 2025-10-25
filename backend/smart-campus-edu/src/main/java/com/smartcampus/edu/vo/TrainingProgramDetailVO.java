package com.smartcampus.edu.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.smartcampus.edu.entity.TrainingProgramCourse;

import java.math.BigDecimal;
import java.util.List;

/**
 * 培养方案详情视图对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案详细信息，包含课程列表
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TrainingProgramDetailVO extends TrainingProgramVO {

    /**
     * 课程列表
     */
    private List<TrainingProgramCourse> courses;

    /**
     * 课程统计信息
     */
    private CourseStatistics courseStatistics;

    @Data
    public static class CourseStatistics {
        /**
         * 总课程数
         */
        private Integer totalCourses;

        /**
         * 必修课程数
         */
        private Integer requiredCourses;

        /**
         * 选修课程数
         */
        private Integer electiveCourses;

        /**
         * 实践课程数
         */
        private Integer practiceCourses;

        /**
         * 实际总学分
         */
        private BigDecimal actualTotalCredits;

        /**
         * 实际必修学分
         */
        private BigDecimal actualRequiredCredits;

        /**
         * 实际选修学分
         */
        private BigDecimal actualElectiveCredits;

        /**
         * 实际实践学分
         */
        private BigDecimal actualPracticeCredits;
    }
}