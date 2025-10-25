package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Major;
import org.apache.ibatis.annotations.Mapper;

/**
 * 专业信息Mapper接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业管理数据访问层，提供MyBatis-Plus基础CRUD能力
 */
@Mapper
public interface MajorMapper extends BaseMapper<Major> {
}
