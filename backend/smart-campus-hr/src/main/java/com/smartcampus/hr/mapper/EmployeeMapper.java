package com.smartcampus.hr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.hr.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 员工档案Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
