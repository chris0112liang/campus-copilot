package com.smartcampus.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.finance.entity.Invoice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 电子发票Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface InvoiceMapper extends BaseMapper<Invoice> {
}
