package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.CourseAdjustmentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调停课记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Mapper
public interface CourseAdjustmentRecordMapper extends BaseMapper<CourseAdjustmentRecord> {

    /**
     * 检查时间段是否有冲突的调课记录
     * （排除已驳回和已取消的记录）
     */
    @Select("SELECT COUNT(*) FROM course_adjustment_record " +
            "WHERE type = 'ADJUSTMENT' " +
            "AND status NOT IN ('REJECTED', 'CANCELLED') " +
            "AND new_start_time < #{endTime} " +
            "AND new_end_time > #{startTime}")
    int countConflictingRecords(@Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查询指定学期的调停课记录
     */
    List<CourseAdjustmentRecord> selectBySemester(@Param("semester") String semester);
}
