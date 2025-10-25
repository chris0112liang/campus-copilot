package com.smartcampus.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.dto.EmployeeDTO;
import com.smartcampus.hr.dto.ResignationDTO;
import com.smartcampus.hr.entity.Employee;
import com.smartcampus.hr.entity.EmployeeOnboarding;
import com.smartcampus.hr.entity.EmployeeResignation;
import com.smartcampus.hr.mapper.EmployeeMapper;
import com.smartcampus.hr.mapper.EmployeeOnboardingMapper;
import com.smartcampus.hr.mapper.EmployeeResignationMapper;
import com.smartcampus.hr.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;

/**
 * 员工档案服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    private final EmployeeOnboardingMapper onboardingMapper;
    private final EmployeeResignationMapper resignationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long add(EmployeeDTO dto) {
        // 工号唯一性校验
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Employee::getEmployeeCode, dto.getEmployeeCode());
        Employee existing = baseMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("工号已存在");
        }

        // 创建员工
        Employee employee = new Employee();
        BeanUtils.copyProperties(dto, employee);
        baseMapper.insert(employee);

        return employee.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EmployeeDTO dto) {
        // 查询员工
        Employee employee = baseMapper.selectById(dto.getId());
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 更新员工
        BeanUtils.copyProperties(dto, employee);
        baseMapper.updateById(employee);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        // 查询员工
        Employee employee = baseMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 删除员工
        baseMapper.deleteById(id);
    }

    @Override
    public Employee getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Page<Employee> page(int pageNum, int pageSize, String keyword) {
        Page<Employee> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(Employee::getEmployeeCode, keyword)
                    .or()
                    .like(Employee::getName, keyword)
                    .or()
                    .like(Employee::getPhone, keyword)
            );
        }

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onboard(Long employeeId, Integer probationMonths) {
        // 查询员工
        Employee employee = baseMapper.selectById(employeeId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 创建入职记录
        EmployeeOnboarding onboarding = new EmployeeOnboarding();
        onboarding.setEmployeeId(employeeId);
        onboarding.setOnboardingDate(LocalDate.now());
        onboarding.setDepartmentId(employee.getDepartmentId());
        onboarding.setPositionId(employee.getPositionId());
        onboarding.setProbationMonths(probationMonths);
        onboarding.setOnboardingStatus(1); // 已通过

        onboardingMapper.insert(onboarding);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void convertToRegular(Long employeeId) {
        // 查询员工
        Employee employee = baseMapper.selectById(employeeId);
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 校验试用期状态
        if (employee.getEmployeeStatus() != 0) {
            throw new BusinessException("员工不是试用期状态");
        }

        // 校验试用期是否已满
        if (employee.getProbationEndDate().isAfter(LocalDate.now())) {
            throw new BusinessException("试用期未满，不能转正");
        }

        // 更新员工状态
        employee.setEmployeeStatus(1); // 正式
        baseMapper.updateById(employee);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyResignation(ResignationDTO dto) {
        // 查询员工
        Employee employee = baseMapper.selectById(dto.getEmployeeId());
        if (employee == null) {
            throw new BusinessException("员工不存在");
        }

        // 创建离职记录
        EmployeeResignation resignation = new EmployeeResignation();
        BeanUtils.copyProperties(dto, resignation);
        resignation.setHandoverStatus(0); // 待交接
        resignation.setSettlementStatus(0); // 待结算
        resignation.setApprovalStatus(0); // 待审批

        resignationMapper.insert(resignation);

        return resignation.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveResignation(Long resignationId, boolean approved, String comments) {
        // 查询离职记录
        EmployeeResignation resignation = resignationMapper.selectById(resignationId);
        if (resignation == null) {
            throw new BusinessException("离职记录不存在");
        }

        // 校验状态
        if (resignation.getApprovalStatus() != 0) {
            throw new BusinessException("离职记录已审批");
        }

        // 更新审批状态
        resignation.setApprovalStatus(approved ? 1 : 2); // 1-已通过，2-已拒绝
        resignation.setApprover("当前用户"); // 实际应从SecurityContext获取
        resignation.setApproveComments(comments);

        resignationMapper.updateById(resignation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmHandover(Long resignationId) {
        // 查询离职记录
        EmployeeResignation resignation = resignationMapper.selectById(resignationId);
        if (resignation == null) {
            throw new BusinessException("离职记录不存在");
        }

        // 校验审批状态
        if (resignation.getApprovalStatus() != 1) {
            throw new BusinessException("离职申请未通过审批");
        }

        // 更新交接状态
        resignation.setHandoverStatus(1); // 已交接
        resignationMapper.updateById(resignation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settleResignation(Long resignationId) {
        // 查询离职记录
        EmployeeResignation resignation = resignationMapper.selectById(resignationId);
        if (resignation == null) {
            throw new BusinessException("离职记录不存在");
        }

        // 校验审批状态
        if (resignation.getApprovalStatus() != 1) {
            throw new BusinessException("离职申请未通过审批");
        }

        // 校验交接状态
        if (resignation.getHandoverStatus() != 1) {
            throw new BusinessException("离职交接未完成");
        }

        // 更新结算状态
        resignation.setSettlementStatus(1); // 已结算
        resignationMapper.updateById(resignation);

        // 更新员工状态为离职
        Employee employee = baseMapper.selectById(resignation.getEmployeeId());
        employee.setEmployeeStatus(2); // 离职
        baseMapper.updateById(employee);
    }
}
