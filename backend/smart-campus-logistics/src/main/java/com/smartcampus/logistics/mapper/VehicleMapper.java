package com.smartcampus.logistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.logistics.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {
    
    /**
     * 按状态统计车辆数量
     */
    @Select("SELECT COUNT(*) FROM vehicle WHERE status = #{status}")
    Long countByStatus(@Param("status") String status);
}
