package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.EnrollmentConstraint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 选课约束配置Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface EnrollmentConstraintMapper extends BaseMapper<EnrollmentConstraint> {

    /**
     * 根据年级查询选课约束（优先查询特定年级，其次查询全局配置）
     *
     * @param grade 年级
     * @return 选课约束配置
     */
    @Select("SELECT * FROM edu_enrollment_constraint " +
            "WHERE (grade = #{grade} OR grade IS NULL) AND is_active = TRUE AND deleted = FALSE " +
            "ORDER BY grade DESC NULLS LAST LIMIT 1")
    EnrollmentConstraint selectByGrade(@Param("grade") Integer grade);
}
