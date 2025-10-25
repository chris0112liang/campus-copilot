package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.TrainingProgram;
import org.apache.ibatis.annotations.Mapper;

/**
 * 培养方案Mapper接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案数据访问层
 */
@Mapper
public interface TrainingProgramMapper extends BaseMapper<TrainingProgram> {
}