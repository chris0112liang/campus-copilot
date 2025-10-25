package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.Seat;
import org.apache.ibatis.annotations.Mapper;

/**
 * 座位表 Mapper
 */
@Mapper
public interface SeatMapper extends BaseMapper<Seat> {
}
