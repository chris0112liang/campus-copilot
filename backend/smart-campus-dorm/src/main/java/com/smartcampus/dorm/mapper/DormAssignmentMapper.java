package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormAssignment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍分配Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍分配的数据库操作方法
 */
@Mapper
public interface DormAssignmentMapper extends BaseMapper<DormAssignment> {
}
