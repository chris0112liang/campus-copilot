package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.Course;

/**
 * 选课校验服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供选课的11项校验逻辑
 */
public interface EnrollmentValidationService {

    /**
     * 执行完整的选课校验（11项校验）
     *
     * @param studentId 学生ID
     * @param course 待选课程
     * @throws com.smartcampus.common.core.exception.BusinessException 校验不通过时抛出异常
     */
    void validateEnrollment(Long studentId, Course course);

    /**
     * 校验5：专业限制检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     */
    void validateMajorRestriction(Long studentId, Long courseId);

    /**
     * 校验6：年级限制检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     */
    void validateGradeRestriction(Long studentId, Long courseId);

    /**
     * 校验7：前置课程检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     */
    void validatePrerequisiteCourses(Long studentId, Long courseId);

    /**
     * 校验8：互斥课程检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     */
    void validateExcludeCourses(Long studentId, Long courseId, String semester);

    /**
     * 校验9：学分上限检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     */
    void validateCreditLimit(Long studentId, Long courseId, String semester);

    /**
     * 校验10：课程数量上限检查
     *
     * @param studentId 学生ID
     * @param semester 学期
     */
    void validateCourseCountLimit(Long studentId, String semester);

    /**
     * 校验11：上课时间冲突检查
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     */
    void validateTimeConflict(Long studentId, Long courseId, String semester);

    /**
     * 校验12（可选）：学费欠费检查
     *
     * @param studentId 学生ID
     */
    void validateTuitionPayment(Long studentId);
}
