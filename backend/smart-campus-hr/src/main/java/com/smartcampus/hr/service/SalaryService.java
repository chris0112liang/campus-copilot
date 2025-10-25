package com.smartcampus.hr.service;

import com.smartcampus.hr.dto.SalaryAdjustmentDTO;
import com.smartcampus.hr.dto.SalaryDTO;
import com.smartcampus.hr.entity.Salary;
import com.smartcampus.hr.vo.SalaryStatisticsVO;

import java.util.List;

/**
 * 薪资服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface SalaryService {

    /**
     * 生成工资条
     */
    Long generateSalary(SalaryDTO dto);

    /**
     * 批量生成工资条
     */
    List<Long> batchGenerateSalary(Integer year, Integer month);

    /**
     * 发放工资
     */
    void paySalary(Long salaryId);

    /**
     * 查询工资条详情
     */
    Salary getSalaryById(Long id);

    /**
     * 查询员工工资历史
     */
    List<Salary> getEmployeeSalaryHistory(Long employeeId);

    /**
     * 薪资调整申请
     */
    Long applyAdjustment(SalaryAdjustmentDTO dto);

    /**
     * 薪资调整审批
     */
    void approveAdjustment(Long adjustmentId, boolean approved, String comments);

    /**
     * 计算实发工资
     */
    void calculateActualSalary(Long salaryId);
    
    /**
     * 薪资统计
     * 
     * @param year 年份
     * @param month 月份（可选）
     * @return 统计结果
     */
    SalaryStatisticsVO getStatistics(Integer year, Integer month);
}
