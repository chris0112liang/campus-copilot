package com.smartcampus.hr.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.hr.dto.EmployeeDTO;
import com.smartcampus.hr.dto.ResignationDTO;
import com.smartcampus.hr.entity.Employee;

/**
 * 员工档案服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface EmployeeService {

    /**
     * 新增员工
     */
    Long add(EmployeeDTO dto);

    /**
     * 修改员工
     */
    void update(EmployeeDTO dto);

    /**
     * 删除员工
     */
    void delete(Long id);

    /**
     * 查询员工详情
     */
    Employee getById(Long id);

    /**
     * 分页查询员工
     */
    Page<Employee> page(int pageNum, int pageSize, String keyword);

    /**
     * 员工入职
     */
    void onboard(Long employeeId, Integer probationMonths);

    /**
     * 员工转正
     */
    void convertToRegular(Long employeeId);

    /**
     * 离职申请
     */
    Long applyResignation(ResignationDTO dto);

    /**
     * 离职审批
     */
    void approveResignation(Long resignationId, boolean approved, String comments);

    /**
     * 离职交接确认
     */
    void confirmHandover(Long resignationId);

    /**
     * 离职结算
     */
    void settleResignation(Long resignationId);
}
