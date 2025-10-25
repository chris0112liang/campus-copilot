package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Exam;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考试Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供考试安排的数据库操作方法
 */
@Mapper
public interface ExamMapper extends BaseMapper<Exam> {
}