package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormUtilityReading;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 水电费抄表Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface DormUtilityReadingMapper extends BaseMapper<DormUtilityReading> {

    @Select("SELECT * FROM dorm_utility_reading WHERE room_id = #{roomId} AND deleted = 0 ORDER BY reading_date DESC")
    List<DormUtilityReading> selectByRoomId(@Param("roomId") Long roomId);
}
