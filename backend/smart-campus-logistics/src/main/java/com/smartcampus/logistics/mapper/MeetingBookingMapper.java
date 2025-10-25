package com.smartcampus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.logistics.entity.MeetingBooking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议预约Mapper
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Mapper
public interface MeetingBookingMapper extends BaseMapper<MeetingBooking> {
    
    /**
     * 查询冲突的预约记录
     */
    @Select("SELECT * FROM meeting_booking " +
            "WHERE room_id = #{roomId} " +
            "AND status IN ('PENDING', 'APPROVED') " +
            "AND start_time < #{endTime} " +
            "AND end_time > #{startTime}")
    List<MeetingBooking> selectConflictBookings(
        @Param("roomId") Long roomId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );
    
    /**
     * 根据会议室ID查询预约记录
     */
    @Select("SELECT * FROM meeting_booking WHERE room_id = #{roomId} ORDER BY start_time DESC")
    List<MeetingBooking> selectByRoomId(@Param("roomId") Long roomId);
    
    /**
     * 根据会议室和月份查询预约记录
     */
    @Select("SELECT * FROM meeting_booking " +
            "WHERE room_id = #{roomId} " +
            "AND EXTRACT(YEAR FROM start_time) = #{year} " +
            "AND EXTRACT(MONTH FROM start_time) = #{month} " +
            "AND status IN ('APPROVED', 'COMPLETED')")
    List<MeetingBooking> selectByRoomAndMonth(
        @Param("roomId") Long roomId,
        @Param("year") int year,
        @Param("month") int month
    );
}
