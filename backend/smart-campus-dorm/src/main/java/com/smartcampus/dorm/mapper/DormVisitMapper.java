package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormVisit;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍来访登记Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍来访登记的数据访问功能，包括来访记录查询、审批管理等
 */
@Mapper
public interface DormVisitMapper extends BaseMapper<DormVisit> {
}
