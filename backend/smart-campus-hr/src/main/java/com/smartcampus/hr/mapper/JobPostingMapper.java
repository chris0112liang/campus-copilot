package com.smartcampus.hr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.hr.entity.JobPosting;
import org.apache.ibatis.annotations.Mapper;

/**
 * 招聘职位Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface JobPostingMapper extends BaseMapper<JobPosting> {
}
