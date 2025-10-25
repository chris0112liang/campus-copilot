package com.smartcampus.edu.service;

/**
 * 排名统计服务接口
 *
 * 职责：负责专业排名、班级排名统计
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
public interface StudentCreditsRankingService {

    /**
     * 获取学生在专业中的排名
     *
     * @param studentId 学生ID
     * @param semester 学期
     * @return 专业排名（1表示第一名），如果无学分记录返回null
     */
    Integer getRankInMajor(Long studentId, String semester);

    /**
     * 获取学生在班级中的排名
     *
     * @param studentId 学生ID
     * @param semester 学期
     * @return 班级排名（1表示第一名），如果无学分记录返回null
     */
    Integer getRankInClass(Long studentId, String semester);
}
