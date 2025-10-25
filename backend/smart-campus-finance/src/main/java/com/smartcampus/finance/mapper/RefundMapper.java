package com.smartcampus.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.finance.entity.Refund;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退费记录Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface RefundMapper extends BaseMapper<Refund> {
}
