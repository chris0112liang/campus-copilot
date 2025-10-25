package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 宿舍房间Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍房间的数据库操作方法
 */
@Mapper
public interface DormRoomMapper extends BaseMapper<DormRoom> {

    /**
     * 增加房间已入住人数
     *
     * @param roomId 房间ID
     * @return 影响的行数
     */
    @Update("UPDATE dorm_room SET occupied = occupied + 1 WHERE id = #{roomId} AND occupied < capacity AND deleted = 0")
    int incrementOccupied(@Param("roomId") Long roomId);

    /**
     * 减少房间已入住人数
     *
     * @param roomId 房间ID
     * @return 影响的行数
     */
    @Update("UPDATE dorm_room SET occupied = occupied - 1 WHERE id = #{roomId} AND occupied > 0 AND deleted = 0")
    int decrementOccupied(@Param("roomId") Long roomId);
}
