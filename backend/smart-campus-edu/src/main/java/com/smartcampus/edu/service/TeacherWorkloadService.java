package com.smartcampus.edu.service;

import com.smartcampus.edu.vo.TeacherSalaryVO;
import com.smartcampus.edu.vo.TeacherWorkloadVO;

import java.util.List;

/**
 * 教师工作量统计服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @updated 2025-10-18 (TDD新增方法)
 */
public interface TeacherWorkloadService {

    /**
     * 统计教师工作量
     *
     * @param teacherId 教师ID
     * @param semester  学期
     * @return 工作量统计结果
     */
    TeacherWorkloadVO calculateWorkload(Long teacherId, String semester);

    /**
     * 查询教师工作量历史
     *
     * @param teacherId 教师ID
     * @return 工作量历史列表
     */
    List<TeacherWorkloadVO> getWorkloadHistory(Long teacherId);

    /**
     * 查询学期工作量排名
     *
     * @param semester 学期
     * @param topN     排名前N位
     * @return 工作量排名列表
     */
    List<TeacherWorkloadVO> getWorkloadRanking(String semester, Integer topN);

    /**
     * 批量统计学期工作量
     *
     * @param semester 学期
     * @return 是否成功
     */
    boolean batchCalculateWorkload(String semester);

    // ========== TDD新增方法 (2025-10-18) ==========

    /**
     * 计算教师工资
     *
     * @param teacherId 教师ID
     * @param month     月份（格式：2025-01）
     * @return 工资信息
     */
    TeacherSalaryVO calculateSalary(Long teacherId, String month);

    /**
     * 获取月度报表
     *
     * @param month 月份（格式：2025-01）
     * @return 月度报表列表
     */
    List<TeacherWorkloadVO> getMonthlyReport(String month);

    /**
     * 导出工作量报表（Excel）
     *
     * @param semester 学期
     * @return Excel文件字节数组
     */
    byte[] exportWorkloadReport(String semester);
}
