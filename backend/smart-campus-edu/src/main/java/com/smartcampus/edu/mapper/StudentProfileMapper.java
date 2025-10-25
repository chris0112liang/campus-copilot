package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.StudentProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 学生档案Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface StudentProfileMapper extends BaseMapper<StudentProfile> {

    /**
     * 根据学生用户ID查询档案
     *
     * @param studentId 学生用户ID
     * @return 学生档案
     */
    @Select("SELECT * FROM student_profile WHERE student_id = #{studentId} AND deleted = FALSE LIMIT 1")
    StudentProfile selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据学号查询档案
     *
     * @param studentNo 学号
     * @return 学生档案
     */
    @Select("SELECT * FROM student_profile WHERE student_no = #{studentNo} AND deleted = FALSE LIMIT 1")
    StudentProfile selectByStudentNo(@Param("studentNo") String studentNo);
}
