package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.StudentCreditsVO;

/**
 * 学生学分统计服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供学分计算、GPA计算、排名计算等功能
 */
public interface StudentCreditsService {

    /**
     * 计算学生学分
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 学分统计信息
     */
    StudentCreditsVO calculateCredits(Long studentId, String semester);

    /**
     * 成绩发布时更新学分统计
     *
     * @param studentId 学生ID
     * @param semester  学期
     */
    void updateCreditsOnScorePublish(Long studentId, String semester);

    /**
     * 查询学分进度
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 学分进度信息
     */
    CreditProgressVO getCreditProgress(Long studentId, String semester);

    /**
     * 查询我的学分统计
     *
     * @param semester 学期
     * @return 学分统计信息
     */
    StudentCreditsVO getMyCredits(String semester);

    /**
     * 查询我的学分进度
     *
     * @param semester 学期
     * @return 学分进度信息
     */
    CreditProgressVO getMyCreditProgress(String semester);

    /**
     * 计算GPA
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return GPA值
     */
    java.math.BigDecimal calculateGPA(Long studentId, String semester);

    /**
     * 查询专业排名
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 排名（从1开始）
     */
    Integer getRankInMajor(Long studentId, String semester);

    /**
     * 查询班级排名
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 排名（从1开始）
     */
    Integer getRankInClass(Long studentId, String semester);
}
