package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.dto.PaymentDTO;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.mapper.StudentFeeMapper;
import com.smartcampus.finance.service.PaymentRecordService;
import com.smartcampus.finance.vo.PaymentRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 缴费记录服务实现类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Service
@RequiredArgsConstructor
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    private final StudentFeeMapper studentFeeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPayment(PaymentDTO dto) {
        StudentFee fee = studentFeeMapper.selectById(dto.getFeeId());
        if (fee == null) {
            throw new BusinessException("账单不存在");
        }
        if (fee.getPaymentStatus() == 2) {
            throw new BusinessException("该账单已缴清，无需再次缴费");
        }
        if (dto.getPaymentAmount() == null || dto.getPaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("缴费金额必须大于0");
        }
        if (dto.getPaymentAmount().compareTo(fee.getUnpaidAmount()) > 0) {
            throw new BusinessException("缴费金额不能大于欠费金额");
        }

        PaymentRecord record = new PaymentRecord();
        record.setStudentId(fee.getStudentId());
        record.setStudentName(fee.getStudentName());
        record.setStudentNo(fee.getStudentNo());
        record.setFeeId(dto.getFeeId());
        record.setBillNo(fee.getBillNo());
        record.setPaymentAmount(dto.getPaymentAmount());
        record.setPaymentMethod(dto.getPaymentMethod());
        record.setPaymentStatus(1);
        record.setTransactionNo(generateTransactionNo());
        record.setChannelTransactionNo(dto.getChannelTransactionNo());
        record.setInitiateTime(LocalDateTime.now());
        record.setCompleteTime(LocalDateTime.now());
        record.setOperatorId(dto.getOperatorId());
        record.setOperatorName(dto.getOperatorName());
        record.setRemark(dto.getRemark());
        baseMapper.insert(record);

        studentFeeMapper.updatePaidAmount(dto.getFeeId(), dto.getPaymentAmount());

        StudentFee updatedFee = studentFeeMapper.selectById(dto.getFeeId());
        Integer newStatus;
        if (updatedFee.getUnpaidAmount().compareTo(BigDecimal.ZERO) <= 0) {
            newStatus = 2;
        } else if (updatedFee.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
            newStatus = 1;
        } else {
            newStatus = 0;
        }
        if (!newStatus.equals(updatedFee.getPaymentStatus())) {
            updatedFee.setPaymentStatus(newStatus);
            studentFeeMapper.updateById(updatedFee);
        }
        return record.getId();
    }

    @Override
    public PaymentRecordVO getById(Long id) {
        PaymentRecord record = baseMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("缴费记录不存在");
        }
        return convertToVO(record);
    }

    @Override
    public Page<PaymentRecordVO> page(Integer current, Integer size, String studentName, String studentNo, Integer paymentMethod, Integer paymentStatus) {
        Page<PaymentRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(studentName), PaymentRecord::getStudentName, studentName)
                .eq(StringUtils.hasText(studentNo), PaymentRecord::getStudentNo, studentNo)
                .eq(paymentMethod != null, PaymentRecord::getPaymentMethod, paymentMethod)
                .eq(paymentStatus != null, PaymentRecord::getPaymentStatus, paymentStatus)
                .orderByDesc(PaymentRecord::getCompleteTime);
        Page<PaymentRecord> resultPage = baseMapper.selectPage(page, queryWrapper);
        Page<PaymentRecordVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<PaymentRecordVO> voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public Page<PaymentRecordVO> pageByFeeId(Long feeId, Integer current, Integer size) {
        Page<PaymentRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentRecord::getFeeId, feeId).orderByDesc(PaymentRecord::getCompleteTime);
        Page<PaymentRecord> resultPage = baseMapper.selectPage(page, queryWrapper);
        Page<PaymentRecordVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        List<PaymentRecordVO> voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public String generateReceipt(Long recordId) {
        PaymentRecord record = baseMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("缴费记录不存在");
        }
        if (record.getPaymentStatus() != 1) {
            throw new BusinessException("只有支付成功的记录才能生成收据");
        }
        String receiptNo = generateReceiptNo();
        record.setReceiptNo(receiptNo);
        baseMapper.updateById(record);
        return receiptNo;
    }

    private String generateTransactionNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = String.format("%06d", new Random().nextInt(1000000));
        return "PAY" + dateStr + randomStr;
    }

    private String generateReceiptNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "RCP" + dateStr;
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.likeRight(PaymentRecord::getReceiptNo, prefix);
        long count = baseMapper.selectCount(queryWrapper);
        String sequence = String.format("%06d", count + 1);
        return prefix + sequence;
    }

    private PaymentRecordVO convertToVO(PaymentRecord record) {
        PaymentRecordVO vo = new PaymentRecordVO();
        BeanUtils.copyProperties(record, vo);
        vo.setPaymentMethodName(getPaymentMethodName(record.getPaymentMethod()));
        vo.setPaymentStatusName(getPaymentStatusName(record.getPaymentStatus()));
        return vo;
    }

    private String getPaymentMethodName(Integer method) {
        if (method == null) return "未知";
        return switch (method) {
            case 1 -> "现金";
            case 2 -> "银行转账";
            case 3 -> "支付宝";
            case 4 -> "微信支付";
            case 5 -> "银行卡";
            default -> "未知";
        };
    }

    private String getPaymentStatusName(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待支付";
            case 1 -> "支付成功";
            case 2 -> "支付失败";
            case 3 -> "已退款";
            default -> "未知";
        };
    }
}
