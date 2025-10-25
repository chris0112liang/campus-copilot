package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.SeatReservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 座位预约 Mapper
 *
 * @author BaSui
 * @date 2025-10-23
 */
@Mapper
public interface SeatReservationMapper extends BaseMapper<SeatReservation> {

    /**
     * 查询用户的违约记录
     *
     * @param userId 用户ID
     * @return 违约记录列表
     */
    @Select("SELECT * FROM library_seat_reservation " +
            "WHERE user_id = #{userId} " +
            "AND status = 'VIOLATED' " +
            "AND deleted = 0 " +
            "ORDER BY create_time DESC")
    List<SeatReservation> selectViolationRecords(Long userId);
}
