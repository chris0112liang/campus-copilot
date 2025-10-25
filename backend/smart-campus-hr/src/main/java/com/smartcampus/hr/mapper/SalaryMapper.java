package com.smartcampus.hr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.hr.entity.Salary;
import org.apache.ibatis.annotations.Mapper;

/**
 * 薪资记录Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface SalaryMapper extends BaseMapper<Salary> {
}
