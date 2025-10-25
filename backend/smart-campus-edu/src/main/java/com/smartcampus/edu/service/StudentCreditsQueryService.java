package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.CreditProgressVO;
import com.smartcampus.edu.vo.StudentCreditsVO;

/**
 * 学分查询服务接口
 *
 * 职责：负责学分进度查询、我的学分查询
 * 
 * @author BaSui (TDD Green)
 * @date 2025-10-16
 */
public interface StudentCreditsQueryService {

    /**
     * 获取学分进度
     *
     * @param studentId 学生ID
     * @param semester 学期
     * @return 学分进度VO（包含完成率、剩余学分等）
     */
    CreditProgressVO getCreditProgress(Long studentId, String semester);

    /**
     * 获取我的学分（当前登录学生）
     *
     * @param semester 学期
     * @return 学分统计VO
     */
    StudentCreditsVO getMyCredits(String semester);

    /**
     * 获取我的学分进度（当前登录学生）
     *
     * @param semester 学期
     * @return 学分进度VO
     */
    CreditProgressVO getMyCreditProgress(String semester);
}
