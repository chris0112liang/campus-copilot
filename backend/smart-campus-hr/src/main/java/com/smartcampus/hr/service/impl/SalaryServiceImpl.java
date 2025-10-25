package com.smartcampus.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.dto.SalaryAdjustmentDTO;
import com.smartcampus.hr.dto.SalaryDTO;
import com.smartcampus.hr.entity.Employee;
import com.smartcampus.hr.entity.Salary;
import com.smartcampus.hr.entity.SalaryAdjustment;
import com.smartcampus.hr.mapper.EmployeeMapper;
import com.smartcampus.hr.mapper.SalaryAdjustmentMapper;
import com.smartcampus.hr.mapper.SalaryMapper;
import com.smartcampus.hr.service.SalaryService;
import com.smartcampus.hr.vo.SalaryStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 薪资服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class SalaryServiceImpl implements SalaryService {

    private final SalaryMapper salaryMapper;
    private final SalaryAdjustmentMapper adjustmentMapper;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateSalary(SalaryDTO dto) {
        // 查询员工
        Employee employee = employeeMapper.selectById(dto.getEmployeeId());
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 创建工资条
        Salary salary = new Salary();
        BeanUtils.copyProperties(dto, salary);

        // 计算实发工资
        BigDecimal actualSalary = calculateActualSalaryAmount(salary);
        salary.setActualSalary(actualSalary);
        salary.setPaymentStatus(0); // 待发放

        salaryMapper.insert(salary);

        return salary.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> batchGenerateSalary(Integer year, Integer month) {
        // 查询所有在职员工
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getEmployeeStatus, 1); // 正式员工
        List<Employee> employees = employeeMapper.selectList(wrapper);

        List<Long> salaryIds = new ArrayList<>();
        for (Employee employee : employees) {
            // 为每个员工生成工资条（当前使用默认值）
            // 扩展建议：完善薪资项配置查询
            // 方案1：从hr_salary_config表查询员工的薪资配置
            // SalaryConfig config = salaryConfigMapper.selectByEmployeeId(employee.getId());
            // dto.setBasicSalary(config.getBasicSalary());
            // 
            // 方案2：从员工合同表查询
            // Contract contract = contractMapper.selectActiveByEmployeeId(employee.getId());
            // dto.setBasicSalary(contract.getBasicSalary());
            
            SalaryDTO dto = new SalaryDTO();
            dto.setEmployeeId(employee.getId());
            dto.setSalaryYear(year);
            dto.setSalaryMonth(month);
            dto.setBasicSalary(new BigDecimal("8000")); // 默认基本工资，待从配置表查询
            dto.setPerformanceBonus(BigDecimal.ZERO);
            dto.setAllowance(BigDecimal.ZERO);
            dto.setOvertimePay(BigDecimal.ZERO);
            dto.setSocialInsurance(new BigDecimal("800")); // 默认社保，待从配置表查询
            dto.setHousingFund(new BigDecimal("960")); // 默认公积金，待从配置表查询
            dto.setTaxAmount(new BigDecimal("500")); // 默认税额，待根据工资计算

            Long salaryId = generateSalary(dto);
            salaryIds.add(salaryId);
        }

        return salaryIds;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySalary(Long salaryId) {
        // 查询工资条
        Salary salary = salaryMapper.selectById(salaryId);
        if (salary == null) {
            throw new BusinessException("工资条不存在");
        }

        // 校验状态
        if (salary.getPaymentStatus() == 1) {
            throw new BusinessException("工资已发放，不能重复发放");
        }

        // 更新状态
        salary.setPaymentStatus(1); // 已发放
        salaryMapper.updateById(salary);
    }

    @Override
    public Salary getSalaryById(Long id) {
        return salaryMapper.selectById(id);
    }

    @Override
    public List<Salary> getEmployeeSalaryHistory(Long employeeId) {
        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Salary::getEmployeeId, employeeId);
        wrapper.orderByDesc(Salary::getSalaryYear);
        wrapper.orderByDesc(Salary::getSalaryMonth);
        return salaryMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyAdjustment(SalaryAdjustmentDTO dto) {
        // 查询员工
        Employee employee = employeeMapper.selectById(dto.getEmployeeId());
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 创建调整记录
        SalaryAdjustment adjustment = new SalaryAdjustment();
        BeanUtils.copyProperties(dto, adjustment);
        adjustment.setApprovalStatus(0); // 待审批

        adjustmentMapper.insert(adjustment);

        return adjustment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveAdjustment(Long adjustmentId, boolean approved, String comments) {
        // 查询调整记录
        SalaryAdjustment adjustment = adjustmentMapper.selectById(adjustmentId);
        if (adjustment == null) {
            throw new BusinessException("调整记录不存在");
        }

        // 校验状态
        if (adjustment.getApprovalStatus() != 0) {
            throw new BusinessException("调整记录已审批");
        }

        // 更新审批状态
        adjustment.setApprovalStatus(approved ? 1 : 2); // 1-已通过，2-已拒绝
        adjustment.setApprover("当前用户"); // 实际应从SecurityContext获取
        adjustment.setApproveComments(comments);

        adjustmentMapper.updateById(adjustment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateActualSalary(Long salaryId) {
        // 查询工资条
        Salary salary = salaryMapper.selectById(salaryId);
        if (salary == null) {
            throw new BusinessException("工资条不存在");
        }

        // 计算实发工资
        BigDecimal actualSalary = calculateActualSalaryAmount(salary);
        salary.setActualSalary(actualSalary);

        salaryMapper.updateById(salary);
    }

    @Override
    public SalaryStatisticsVO getStatistics(Integer year, Integer month) {
        // 构建查询条件
        LambdaQueryWrapper<Salary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Salary::getSalaryYear, year);
        if (month != null) {
            wrapper.eq(Salary::getSalaryMonth, month);
        }
        
        // 查询薪资记录
        List<Salary> salaries = salaryMapper.selectList(wrapper);
        
        // 如果没有数据，返回空统计
        if (salaries.isEmpty()) {
            return SalaryStatisticsVO.builder()
                    .year(year)
                    .month(month)
                    .totalCount(0L)
                    .paidCount(0L)
                    .unpaidCount(0L)
                    .totalSalary(BigDecimal.ZERO)
                    .averageSalary(BigDecimal.ZERO)
                    .maxSalary(BigDecimal.ZERO)
                    .minSalary(BigDecimal.ZERO)
                    .build();
        }
        
        // 统计计算
        long totalCount = salaries.size();
        long paidCount = salaries.stream().filter(s -> s.getPaymentStatus() == 1).count();
        long unpaidCount = totalCount - paidCount;
        
        BigDecimal totalSalary = salaries.stream()
                .map(Salary::getActualSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal averageSalary = totalSalary.divide(
                BigDecimal.valueOf(totalCount), 2, RoundingMode.HALF_UP);
        
        BigDecimal maxSalary = salaries.stream()
                .map(Salary::getActualSalary)
                .max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
        
        BigDecimal minSalary = salaries.stream()
                .map(Salary::getActualSalary)
                .min(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
        
        return SalaryStatisticsVO.builder()
                .year(year)
                .month(month)
                .totalCount(totalCount)
                .paidCount(paidCount)
                .unpaidCount(unpaidCount)
                .totalSalary(totalSalary)
                .averageSalary(averageSalary)
                .maxSalary(maxSalary)
                .minSalary(minSalary)
                .build();
    }
    
    /**
     * 计算实发工资
     * 实发工资 = 基本工资 + 绩效奖金 + 补贴 + 加班费 - 社保 - 公积金 - 个税
     */
    private BigDecimal calculateActualSalaryAmount(Salary salary) {
        BigDecimal total = salary.getBasicSalary()
                .add(salary.getPerformanceBonus())
                .add(salary.getAllowance())
                .add(salary.getOvertimePay());

        BigDecimal deductions = salary.getSocialInsurance()
                .add(salary.getHousingFund())
                .add(salary.getTaxAmount());

        return total.subtract(deductions);
    }
}
