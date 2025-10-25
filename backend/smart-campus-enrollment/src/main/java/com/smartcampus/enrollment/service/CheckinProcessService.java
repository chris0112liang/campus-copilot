package com.smartcampus.enrollment.service;

import com.smartcampus.enrollment.vo.CheckinProcessVO;
import com.smartcampus.enrollment.vo.CheckinStatisticsVO;

/**
 * 报到流程服务接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
public interface CheckinProcessService {

    /**
     * 查询报到流程
     *
     * @param studentId 学生ID
     * @return 报到流程VO
     */
    CheckinProcessVO getCheckinProcess(Long studentId);

    /**
     * 部门签到
     *
     * @param studentId 学生ID
     * @param deptCode 部门代码
     * @param operatorId 操作员ID
     * @param operatorName 操作员姓名
     */
    void signByDepartment(Long studentId, String deptCode, Long operatorId, String operatorName);

    /**
     * 获取报到统计
     *
     * @param year 报到年份（可选）
     * @return 报到统计VO
     */
    CheckinStatisticsVO getStatistics(Integer year);

    /**
     * 初始化报到流程
     *
     * @param studentId 学生ID
     * @param checkinYear 报到年份
     * @return 报到流程ID
     */
    Long initCheckinProcess(Long studentId, Integer checkinYear);

    /**
     * 跳过某个步骤（特殊情况）
     *
     * @param studentId 学生ID
     * @param deptCode 部门代码
     * @param reason 跳过原因
     */
    void skipStep(Long studentId, String deptCode, String reason);
}
