package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Class;
import org.apache.ibatis.annotations.Mapper;

/**
 * 班级Mapper接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级数据访问层,提供基础CRUD操作
 */
@Mapper
public interface ClassMapper extends BaseMapper<Class> {
}
