package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormBed;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 宿舍床位Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍床位的数据访问功能，包括CRUD操作、床位状态更新、学生分配等
 */
@Mapper
public interface DormBedMapper extends BaseMapper<DormBed> {

    /**
     * 占用床位（设置床位状态为已占用，并关联学生信息）
     *
     * @param bedId 床位ID，不能为null
     * @param studentId 学生ID，不能为null
     * @param studentName 学生姓名，不能为空
     * @param studentNo 学号，不能为空
     * @return 影响的行数（1表示成功，0表示失败）
     * @description 原子性地占用床位，将床位状态改为2（已占用），并记录学生信息和分配日期
     */
    @Update("UPDATE dorm_bed SET bed_status = 2, student_id = #{studentId}, " +
            "student_name = #{studentName}, student_no = #{studentNo}, assign_date = CURRENT_DATE " +
            "WHERE id = #{bedId} AND bed_status = 1")
    int occupyBed(@Param("bedId") Long bedId,
                  @Param("studentId") Long studentId,
                  @Param("studentName") String studentName,
                  @Param("studentNo") String studentNo);

    /**
     * 释放床位（清空学生信息，恢复床位状态为可用）
     *
     * @param bedId 床位ID，不能为null
     * @return 影响的行数（1表示成功，0表示失败）
     * @description 原子性地释放床位，将床位状态改为1（可用），清空学生信息，并记录释放日期
     */
    @Update("UPDATE dorm_bed SET bed_status = 1, student_id = NULL, " +
            "student_name = NULL, student_no = NULL, release_date = CURRENT_DATE " +
            "WHERE id = #{bedId} AND bed_status = 2")
    int releaseBed(@Param("bedId") Long bedId);
}
