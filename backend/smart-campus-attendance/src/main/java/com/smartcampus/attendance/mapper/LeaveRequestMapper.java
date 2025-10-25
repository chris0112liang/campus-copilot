package com.smartcampus.attendance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.attendance.entity.LeaveRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 请假申请Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface LeaveRequestMapper extends BaseMapper<LeaveRequest> {
}
