package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 选课记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供学生选课记录的数据库操作方法
 */
@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {
    
    /**
     * 统计课程选课人数
     * 
     * @param courseId 课程ID
     * @return 选课人数
     */
    int countByCourseId(@Param("courseId") Long courseId);
    
    /**
     * 根据学生ID、课程ID和学期查询选课记录
     * 
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     * @return 选课记录
     */
    Enrollment selectByStudentAndCourse(@Param("studentId") Long studentId, 
                                        @Param("courseId") Long courseId,
                                        @Param("semester") String semester);
    
    /**
     * 删除选课记录（退选）
     * 
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @param semester 学期
     * @return 删除的记录数
     */
    int deleteByStudentAndCourse(@Param("studentId") Long studentId, 
                                  @Param("courseId") Long courseId,
                                  @Param("semester") String semester);
}