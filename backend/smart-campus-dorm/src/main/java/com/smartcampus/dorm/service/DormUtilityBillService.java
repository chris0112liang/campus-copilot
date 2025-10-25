package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormUtilityBill;
import com.smartcampus.dorm.entity.DormUtilityReading;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * 水电费管理服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface DormUtilityBillService {

    boolean createReading(DormUtilityReading reading);
    
    boolean generateBill(DormUtilityBill bill);
    
    boolean payBill(Long billId, BigDecimal amount, String paymentMethod);
    
    List<DormUtilityReading> getRoomReadings(Long roomId);
    
    List<DormUtilityBill> getRoomBills(Long roomId);
    
    Page<DormUtilityBill> getUnpaidBills(Page<DormUtilityBill> page);
    
    BigDecimal calculateTotalAmount(Long roomId, YearMonth month);
}
