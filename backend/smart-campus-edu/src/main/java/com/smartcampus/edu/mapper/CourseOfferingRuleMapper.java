package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.CourseOfferingRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 课程开设规则Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface CourseOfferingRuleMapper extends BaseMapper<CourseOfferingRule> {

    /**
     * 根据课程ID查询开设规则
     *
     * @param courseId 课程ID
     * @return 课程开设规则
     */
    @Select("SELECT * FROM edu_course_offering_rule WHERE course_id = #{courseId} AND deleted = FALSE LIMIT 1")
    CourseOfferingRule selectByCourseId(@Param("courseId") Long courseId);
}
