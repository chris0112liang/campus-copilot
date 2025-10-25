package com.smartcampus.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.finance.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 缴费记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
}
