package com.smartcampus.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.dorm.entity.DormTransferRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍调换申请Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍调换申请的数据访问功能，包括调换申请查询、审批管理等
 */
@Mapper
public interface DormTransferRequestMapper extends BaseMapper<DormTransferRequest> {
}
