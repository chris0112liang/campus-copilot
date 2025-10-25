package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.EnrollmentConflictResult;

import java.util.List;

/**
 * 选课冲突检测服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 1: 选课冲突检测增强 - 提供精确和全面的冲突检测
 */
public interface EnrollmentConflictDetectionService {

    /**
     * 检测时间冲突
     * 
     * <p>检测待选课程与学生已选课程是否存在时间冲突，包括：
     * <ul>
     *   <li>同一星期</li>
     *   <li>周次重叠</li>
     *   <li>时间段重叠</li>
     * </ul>
     *
     * @param studentId 学生ID
     * @param courseId  待选课程ID
     * @param semester  学期
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkTimeConflict(Long studentId, Long courseId, String semester);

    /**
     * 检测容量限制
     * 
     * <p>检测课程容量是否已满，实时检查课程剩余名额。
     *
     * @param courseId 课程ID
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkCapacityLimit(Long courseId);

    /**
     * 检测前置课程
     * 
     * <p>检测学生是否完成前置课程要求，支持两种逻辑：
     * <ul>
     *   <li>logic=0：全部通过（AND逻辑）</li>
     *   <li>logic=1：任意通过（OR逻辑）</li>
     * </ul>
     *
     * @param studentId            学生ID
     * @param prerequisiteCourseIds 前置课程ID列表
     * @param logic                逻辑类型（0-全部通过，1-任意通过）
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkPrerequisites(Long studentId, 
                                               List<Long> prerequisiteCourseIds, 
                                               Integer logic);

    /**
     * 检测互斥课程
     * 
     * <p>检测学生是否已选互斥课程（同类课程只能选一门）。
     *
     * @param studentId       学生ID
     * @param excludeCourseIds 互斥课程ID列表
     * @param semester        学期
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkMutualExclusion(Long studentId, 
                                                  List<Long> excludeCourseIds, 
                                                  String semester);

    /**
     * 检测同教师课程冲突
     * 
     * <p>检测学生是否已选该教师的其他课程，且时间冲突。
     *
     * @param studentId 学生ID
     * @param courseId  待选课程ID
     * @param semester  学期
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkSameTeacher(Long studentId, Long courseId, String semester);

    /**
     * 综合冲突检测
     * 
     * <p>执行所有冲突检测项，返回第一个检测到的冲突，如果全部通过则返回无冲突结果。
     * 
     * <p>检测顺序：
     * <ol>
     *   <li>容量限制</li>
     *   <li>时间冲突</li>
     *   <li>前置课程</li>
     *   <li>互斥课程</li>
     *   <li>同教师课程</li>
     * </ol>
     *
     * @param studentId 学生ID
     * @param courseId  待选课程ID
     * @param semester  学期
     * @return 冲突检测结果
     */
    EnrollmentConflictResult checkAllConflicts(Long studentId, Long courseId, String semester);
}
