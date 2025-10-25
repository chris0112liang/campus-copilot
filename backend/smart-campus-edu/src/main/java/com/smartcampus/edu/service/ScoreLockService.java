package com.smartcampus.edu.service;

/**
 * 成绩锁定服务接口
 *
 * @author BaSui
 * @date 2025-10-16
 */
public interface ScoreLockService {

    /**
     * 锁定成绩
     * 
     * <p>成绩发布后自动调用此方法锁定</p>
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @param userId 锁定人ID（发布成绩的教师）
     * @throws com.smartcampus.common.core.exception.BusinessException 如果已锁定
     */
    void lockScore(Long courseId, String semester, Long userId);

    /**
     * 解锁成绩
     * 
     * <p>仅锁定者本人可以解锁</p>
     * <p>未来可扩展为需要审批流程</p>
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @param userId 解锁人ID
     * @throws com.smartcampus.common.core.exception.BusinessException 如果未锁定或非锁定者
     */
    void unlockScore(Long courseId, String semester, Long userId);

    /**
     * 检查成绩是否已锁定
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return true-已锁定，false-未锁定
     */
    boolean isScoreLocked(Long courseId, String semester);
}
