package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.ClassroomReservation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 教室预约Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约数据访问层
 */
@Mapper
public interface ClassroomReservationMapper extends BaseMapper<ClassroomReservation> {
}
