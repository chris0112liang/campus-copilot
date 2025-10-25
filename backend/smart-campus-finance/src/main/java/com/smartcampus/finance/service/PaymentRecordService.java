package com.smartcampus.finance.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.finance.vo.PaymentRecordVO;
import com.smartcampus.finance.dto.PaymentDTO;
import com.smartcampus.finance.entity.PaymentRecord;

public interface PaymentRecordService extends IService<PaymentRecord> {
    Long createPayment(PaymentDTO dto);
    PaymentRecordVO getById(Long id);
    Page<PaymentRecordVO> page(Integer current, Integer size, String studentName, String studentNo, Integer paymentMethod, Integer paymentStatus);
    Page<PaymentRecordVO> pageByFeeId(Long feeId, Integer current, Integer size);
    String generateReceipt(Long recordId);
}
