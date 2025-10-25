package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 课程Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供课程的数据库操作方法
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    @Update("UPDATE edu_course SET enrolled = enrolled + #{delta} " +
            "WHERE id = #{courseId} AND deleted = 0")
    int incrementEnrolled(@Param("courseId") Long courseId, @Param("delta") int delta);
    
    /**
     * 增加课程已选人数（带容量检查）
     * 使用乐观锁确保不超过课程容量
     */
    @Update("UPDATE edu_course SET enrolled = enrolled + 1 " +
            "WHERE id = #{courseId} AND enrolled < capacity AND deleted = 0")
    int incrementEnrolledWithCapacityCheck(@Param("courseId") Long courseId);
    
    /**
     * 减少课程已选人数
     */
    @Update("UPDATE edu_course SET enrolled = enrolled - 1 " +
            "WHERE id = #{courseId} AND enrolled > 0 AND deleted = 0")
    int decrementEnrolled(@Param("courseId") Long courseId);

    /**
     * 查询所有有效课程
     *
     * <p>采用固定 SQL，避免在 PostgreSQL 中引用不存在的 deleted_at 字段。</p>
     *
     * @return 课程列表
     */
    @Select("SELECT id, course_name, course_code, teacher_id, credit, total_hours, semester, capacity, enrolled, " +
            "status, description, remark, enroll_start_time, enroll_end_time, drop_end_time, version, course_type, " +
            "course_level, create_time, update_time, deleted FROM edu_course WHERE deleted = 0")
    List<Course> selectAllActive();
}
