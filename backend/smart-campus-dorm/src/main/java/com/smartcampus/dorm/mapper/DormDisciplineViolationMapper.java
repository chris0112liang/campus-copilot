package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormDisciplineViolation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宿舍违纪记录Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface DormDisciplineViolationMapper extends BaseMapper<DormDisciplineViolation> {

    /**
     * 查询学生违纪记录
     *
     * @param studentId 学生ID
     * @return 违纪记录列表
     */
    @Select("SELECT * FROM dorm_discipline_violation WHERE student_id = #{studentId} AND deleted = 0 ORDER BY violation_time DESC")
    List<DormDisciplineViolation> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询房间违纪记录
     *
     * @param roomId 房间ID
     * @return 违纪记录列表
     */
    @Select("SELECT * FROM dorm_discipline_violation WHERE room_id = #{roomId} AND deleted = 0 ORDER BY violation_time DESC")
    List<DormDisciplineViolation> selectByRoomId(@Param("roomId") Long roomId);

    /**
     * 按类型查询违纪记录
     *
     * @param page 分页对象
     * @param type 违纪类型
     * @return 分页结果
     */
    @Select("SELECT * FROM dorm_discipline_violation WHERE violation_type = #{type} AND deleted = 0 ORDER BY violation_time DESC")
    Page<DormDisciplineViolation> selectByType(Page<DormDisciplineViolation> page, @Param("type") Integer type);

    /**
     * 查询待处理违纪记录
     *
     * @param page 分页对象
     * @return 分页结果
     */
    @Select("SELECT * FROM dorm_discipline_violation WHERE status = 0 AND deleted = 0 ORDER BY violation_time DESC")
    Page<DormDisciplineViolation> selectPending(Page<DormDisciplineViolation> page);

    /**
     * 统计学生违纪次数
     *
     * @param studentId 学生ID
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 违纪次数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM dorm_discipline_violation " +
            "WHERE student_id = #{studentId} AND deleted = 0 " +
            "<if test='startTime != null'>AND violation_time >= #{startTime}</if> " +
            "<if test='endTime != null'>AND violation_time &lt;= #{endTime}</if>" +
            "</script>")
    Integer countByStudentId(@Param("studentId") Long studentId,
                            @Param("startTime") LocalDateTime startTime,
                            @Param("endTime") LocalDateTime endTime);

    /**
     * 查询高频违纪学生
     *
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param limit 返回数量
     * @return 学生列表（学生ID、学生姓名、违纪次数）
     */
    @Select("<script>" +
            "SELECT student_id, student_name, COUNT(*) as violation_count " +
            "FROM dorm_discipline_violation " +
            "WHERE deleted = 0 " +
            "<if test='startTime != null'>AND violation_time >= #{startTime}</if> " +
            "<if test='endTime != null'>AND violation_time &lt;= #{endTime}</if> " +
            "GROUP BY student_id, student_name " +
            "ORDER BY violation_count DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Object> selectFrequentViolators(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime,
                                        @Param("limit") Integer limit);
}
