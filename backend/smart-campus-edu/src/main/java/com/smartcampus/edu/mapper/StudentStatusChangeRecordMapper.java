package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.StudentStatusChangeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 学籍状态变更记录Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface StudentStatusChangeRecordMapper extends BaseMapper<StudentStatusChangeRecord> {

    /**
     * 查询学生的待审批记录数量
     *
     * @param studentId 学生ID
     * @return 待审批记录数量
     */
    @Select("SELECT COUNT(*) FROM student_status_change_record " +
            "WHERE student_id = #{studentId} AND approval_status = 0 AND deleted = 0")
    int countPendingByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学生的所有状态变更记录
     *
     * @param studentId 学生ID
     * @return 状态变更记录列表
     */
    @Select("SELECT * FROM student_status_change_record " +
            "WHERE student_id = #{studentId} AND deleted = 0 " +
            "ORDER BY change_time DESC")
    List<StudentStatusChangeRecord> findByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询所有待审批记录
     *
     * @return 待审批记录列表
     */
    @Select("SELECT * FROM student_status_change_record " +
            "WHERE approval_status = 0 AND deleted = 0 " +
            "ORDER BY change_time ASC")
    List<StudentStatusChangeRecord> findPendingApprovals();
}
