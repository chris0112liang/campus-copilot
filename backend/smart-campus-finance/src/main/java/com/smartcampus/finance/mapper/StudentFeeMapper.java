package com.smartcampus.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.finance.entity.StudentFee;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 学生缴费账单Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface StudentFeeMapper extends BaseMapper<StudentFee> {

    /**
     * 更新已缴金额和欠费金额
     *
     * @param feeId 账单ID
     * @param amount 缴费金额
     */
    void updatePaidAmount(@Param("feeId") Long feeId, @Param("amount") BigDecimal amount);

    /**
     * 增加催缴次数
     *
     * @param feeId 账单ID
     */
    void incrementRemindCount(@Param("feeId") Long feeId);
}
