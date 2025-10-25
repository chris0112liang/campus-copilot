package com.smartcampus.enrollment.integration;

/**
 * 教务系统适配器接口
 * <p>
 * 用于集成教务系统，检查学生毕业资格。
 * 实际使用时可以实现此接口，调用smart-campus-edu模块的相关服务。
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 * @description TDD开发 - 教务系统集成接口（适配器模式）
 */
public interface EducationSystemAdapter {

    /**
     * 检查学生是否满足毕业条件
     * <p>
     * 检查项包括：
     * - 必修课程是否全部及格
     * - 学分是否达到毕业要求（通常需要140学分）
     * - 毕业论文/设计是否通过
     * - 是否有未完成的必修实践环节
     * </p>
     *
     * @param studentId 学生ID
     * @return 毕业资格检查结果
     */
    GraduationQualificationResult checkGraduationQualification(Long studentId);

    /**
     * 毕业资格检查结果
     */
    class GraduationQualificationResult {
        /**
         * 是否合格
         */
        private boolean qualified;

        /**
         * 不合格原因（合格时为空）
         */
        private String reason;

        /**
         * 已获得学分
         */
        private Integer earnedCredits;

        /**
         * 需要学分
         */
        private Integer requiredCredits;

        /**
         * 未通过课程数量
         */
        private Integer failedCourseCount;

        public static GraduationQualificationResult qualified() {
            GraduationQualificationResult result = new GraduationQualificationResult();
            result.qualified = true;
            result.reason = null;
            return result;
        }

        public static GraduationQualificationResult notQualified(String reason) {
            GraduationQualificationResult result = new GraduationQualificationResult();
            result.qualified = false;
            result.reason = reason;
            return result;
        }

        // Getters and Setters
        public boolean isQualified() {
            return qualified;
        }

        public void setQualified(boolean qualified) {
            this.qualified = qualified;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }

        public Integer getEarnedCredits() {
            return earnedCredits;
        }

        public void setEarnedCredits(Integer earnedCredits) {
            this.earnedCredits = earnedCredits;
        }

        public Integer getRequiredCredits() {
            return requiredCredits;
        }

        public void setRequiredCredits(Integer requiredCredits) {
            this.requiredCredits = requiredCredits;
        }

        public Integer getFailedCourseCount() {
            return failedCourseCount;
        }

        public void setFailedCourseCount(Integer failedCourseCount) {
            this.failedCourseCount = failedCourseCount;
        }
    }
}
