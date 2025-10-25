package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormAccessLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍门禁记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍门禁记录的数据访问功能，包括门禁记录查询、统计分析等
 */
@Mapper
public interface DormAccessLogMapper extends BaseMapper<DormAccessLog> {
}
