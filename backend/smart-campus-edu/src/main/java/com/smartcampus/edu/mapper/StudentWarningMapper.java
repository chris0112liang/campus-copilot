package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.StudentWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学生预警记录Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface StudentWarningMapper extends BaseMapper<StudentWarning> {

    /**
     * 查询学生的预警记录（按时间倒序）
     *
     * @param studentId 学生ID
     * @return 预警记录列表
     */
    @Select("SELECT * FROM edu_student_warning " +
            "WHERE student_id = #{studentId} AND deleted = FALSE " +
            "ORDER BY warning_time DESC")
    List<StudentWarning> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学生未处理的预警
     *
     * @param studentId 学生ID
     * @return 预警记录列表
     */
    @Select("SELECT * FROM edu_student_warning " +
            "WHERE student_id = #{studentId} AND status IN (0, 1) AND deleted = FALSE " +
            "ORDER BY warning_level DESC, warning_time DESC")
    List<StudentWarning> selectUnhandledByStudentId(@Param("studentId") Long studentId);

    /**
     * 统计指定条件的预警数量
     *
     * @param warningType 预警类型（可选）
     * @param warningLevel 预警等级（可选）
     * @param status 处理状态（可选）
     * @return 预警数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM edu_student_warning WHERE deleted = FALSE " +
            "<if test='warningType != null'>AND warning_type = #{warningType}</if> " +
            "<if test='warningLevel != null'>AND warning_level = #{warningLevel}</if> " +
            "<if test='status != null'>AND status = #{status}</if>" +
            "</script>")
    Long countByCondition(@Param("warningType") Integer warningType,
                          @Param("warningLevel") Integer warningLevel,
                          @Param("status") Integer status);
}
