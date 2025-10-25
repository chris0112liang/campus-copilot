package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.StudentCreditsVO;

import java.math.BigDecimal;

/**
 * 学分计算服务接口
 *
 * 职责：负责学分计算、GPA计算、成绩发布时更新学分
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
public interface StudentCreditsCalculationService {

    /**
     * 计算学生学分统计
     *
     * @param studentId 学生ID
     * @param semester 学期（如：2025-1）
     * @return 学分统计VO
     */
    StudentCreditsVO calculateCredits(Long studentId, String semester);

    /**
     * 计算学生GPA
     *
     * @param studentId 学生ID
     * @param semester 学期（如：2025-1）
     * @return GPA值
     */
    BigDecimal calculateGPA(Long studentId, String semester);

    /**
     * 成绩发布时更新学分记录
     *
     * @param studentId 学生ID
     * @param semester 学期
     */
    void updateCreditsOnScorePublish(Long studentId, String semester);
}
