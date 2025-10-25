package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.EnrollmentSupplementRecord;
import com.smartcampus.edu.enums.SupplementStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 补退选记录Mapper
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理
 */
@Mapper
public interface EnrollmentSupplementRecordMapper extends BaseMapper<EnrollmentSupplementRecord> {

    /**
     * 根据学生ID查询补退选记录
     */
    List<EnrollmentSupplementRecord> selectByStudentId(@Param("studentId") Long studentId,
                                                        @Param("semester") String semester);

    /**
     * 根据课程ID查询补退选记录
     */
    List<EnrollmentSupplementRecord> selectByCourseId(@Param("courseId") Long courseId,
                                                       @Param("semester") String semester);

    /**
     * 根据状态查询补退选记录
     */
    List<EnrollmentSupplementRecord> selectByStatus(@Param("status") SupplementStatus status,
                                                     @Param("semester") String semester);

    /**
     * 统计补退选数量（按状态）
     */
    int countByStatus(@Param("status") SupplementStatus status,
                      @Param("semester") String semester);
}
