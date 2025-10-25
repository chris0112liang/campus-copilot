package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.ExamSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考试排期Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface ExamScheduleMapper extends BaseMapper<ExamSchedule> {
}
