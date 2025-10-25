package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormUtilityBill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * 水电费账单Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface DormUtilityBillMapper extends BaseMapper<DormUtilityBill> {

    @Select("SELECT * FROM dorm_utility_bill WHERE room_id = #{roomId} AND deleted = 0 ORDER BY billing_month DESC")
    List<DormUtilityBill> selectByRoomId(@Param("roomId") Long roomId);

    @Select("SELECT * FROM dorm_utility_bill WHERE status = 0 AND deleted = 0 ORDER BY billing_month ASC")
    Page<DormUtilityBill> selectUnpaid(Page<DormUtilityBill> page);

    @Select("SELECT SUM(total_amount) FROM dorm_utility_bill WHERE room_id = #{roomId} AND billing_month = #{month} AND deleted = 0")
    BigDecimal sumByRoomIdAndMonth(@Param("roomId") Long roomId, @Param("month") YearMonth month);
}
