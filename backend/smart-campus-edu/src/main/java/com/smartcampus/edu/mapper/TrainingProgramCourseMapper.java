package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.TrainingProgramCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 培养方案课程Mapper接口
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 培养方案课程关联数据访问层
 */
@Mapper
public interface TrainingProgramCourseMapper extends BaseMapper<TrainingProgramCourse> {

    /**
     * 根据培养方案ID查询课程列表
     *
     * @param programId 培养方案ID
     * @return 课程列表
     */
    List<TrainingProgramCourse> selectByProgramId(@Param("programId") Long programId);

    /**
     * 根据培养方案ID删除课程关联
     *
     * @param programId 培养方案ID
     * @return 删除数量
     */
    int deleteByProgramId(@Param("programId") Long programId);
}