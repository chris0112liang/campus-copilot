package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.Department;
import org.apache.ibatis.annotations.Mapper;

/**
 * 部门Mapper接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 部门数据访问层，BaSui我终于把这个SB缺失的Mapper补上了
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

    /**
     * 根据部门编码查询部门
     *
     * @param code 部门编码
     * @return 部门信息
     */
    Department selectByCode(String code);

    /**
     * 查询部门的子部门数量
     *
     * @param parentId 父部门ID
     * @return 子部门数量
     */
    int countByParentId(Long parentId);
}
