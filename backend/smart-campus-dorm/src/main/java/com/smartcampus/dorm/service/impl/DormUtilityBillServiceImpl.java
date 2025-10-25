package com.smartcampus.dorm.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormUtilityBill;
import com.smartcampus.dorm.entity.DormUtilityReading;
import com.smartcampus.dorm.mapper.DormUtilityBillMapper;
import com.smartcampus.dorm.mapper.DormUtilityReadingMapper;
import com.smartcampus.dorm.service.DormUtilityBillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * 水电费管理服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class DormUtilityBillServiceImpl implements DormUtilityBillService {

    private final DormUtilityReadingMapper readingMapper;
    private final DormUtilityBillMapper billMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createReading(DormUtilityReading reading) {
        validateReading(reading);
        return readingMapper.insert(reading) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean generateBill(DormUtilityBill bill) {
        return billMapper.insert(bill) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payBill(Long billId, BigDecimal amount, String paymentMethod) {
        DormUtilityBill bill = billMapper.selectById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("账单不存在: " + billId);
        }
        if (bill.getStatus() == 1) {
            throw new IllegalStateException("账单已支付，无需重复支付");
        }
        
        bill.setStatus(1);
        bill.setPaymentTime(LocalDateTime.now());
        bill.setPaymentMethod(paymentMethod);
        
        return billMapper.updateById(bill) > 0;
    }

    @Override
    public List<DormUtilityReading> getRoomReadings(Long roomId) {
        return readingMapper.selectByRoomId(roomId);
    }

    @Override
    public List<DormUtilityBill> getRoomBills(Long roomId) {
        return billMapper.selectByRoomId(roomId);
    }

    @Override
    public Page<DormUtilityBill> getUnpaidBills(Page<DormUtilityBill> page) {
        return billMapper.selectUnpaid(page);
    }

    @Override
    public BigDecimal calculateTotalAmount(Long roomId, YearMonth month) {
        BigDecimal total = billMapper.sumByRoomIdAndMonth(roomId, month);
        return total != null ? total : BigDecimal.ZERO;
    }

    private void validateReading(DormUtilityReading reading) {
        if (reading.getRoomId() == null) {
            throw new IllegalArgumentException("房间ID不能为空");
        }
        if (reading.getUsage() != null && reading.getUsage().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("用量不能为负数");
        }
    }
}
