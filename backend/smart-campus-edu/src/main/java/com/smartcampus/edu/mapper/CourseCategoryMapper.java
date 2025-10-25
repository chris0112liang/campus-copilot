package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.CourseCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程分类Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface CourseCategoryMapper extends BaseMapper<CourseCategory> {

    /**
     * 根据课程ID查询课程分类
     *
     * @param courseId 课程ID
     * @return 课程分类列表（可能一个课程对多个专业有不同分类）
     */
    List<CourseCategory> selectByCourseId(@Param("courseId") Long courseId);

    /**
     * 根据课程ID和专业ID查询课程分类
     *
     * @param courseId 课程ID
     * @param majorId  专业ID
     * @return 课程分类
     */
    CourseCategory selectByCourseAndMajor(@Param("courseId") Long courseId,
                                          @Param("majorId") Long majorId);
}
