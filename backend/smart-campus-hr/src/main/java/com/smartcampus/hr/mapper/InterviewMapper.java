package com.smartcampus.hr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.hr.entity.Interview;
import org.apache.ibatis.annotations.Mapper;

/**
 * 面试记录Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface InterviewMapper extends BaseMapper<Interview> {
}
