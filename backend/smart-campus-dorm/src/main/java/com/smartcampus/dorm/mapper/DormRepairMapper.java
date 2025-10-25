package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormRepair;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍报修Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍报修的数据库操作方法
 */
@Mapper
public interface DormRepairMapper extends BaseMapper<DormRepair> {
}
