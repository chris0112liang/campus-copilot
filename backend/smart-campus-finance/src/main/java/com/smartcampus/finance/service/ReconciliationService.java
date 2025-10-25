package com.smartcampus.finance.service;

import com.smartcampus.finance.entity.Reconciliation;

import java.time.LocalDate;
import java.util.List;

/**
 * 对账服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface ReconciliationService {

    /**
     * 执行对账
     */
    Reconciliation executeReconciliation(LocalDate reconciliationDate, Integer reconciliationType);

    /**
     * 查询对账记录
     */
    List<Reconciliation> getReconciliationList(LocalDate startDate, LocalDate endDate, Integer reconciliationType);

    /**
     * 检查是否有差异
     */
    boolean hasDifference(Long reconciliationId);
}
