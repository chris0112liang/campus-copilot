package com.smartcampus.attendance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.attendance.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考勤记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}
