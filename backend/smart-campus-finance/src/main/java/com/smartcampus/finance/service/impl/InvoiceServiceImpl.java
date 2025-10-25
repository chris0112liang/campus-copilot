package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.finance.dto.InvoiceRequestDTO;
import com.smartcampus.finance.entity.Invoice;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.enums.InvoiceStatus;
import com.smartcampus.finance.enums.InvoiceType;
import com.smartcampus.finance.integration.TaxPlatformService;
import com.smartcampus.finance.mapper.InvoiceMapper;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import com.smartcampus.finance.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 电子发票服务实现类
 * TDD开发 - 实现使测试通过
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceMapper invoiceMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final TaxPlatformService taxPlatformService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Invoice issueInvoice(InvoiceRequestDTO request) {
        log.info("开具电子发票, 缴费记录ID: {}, 抬头: {}", request.getPaymentId(), request.getTitle());

        // 1. 查询缴费记录
        PaymentRecord payment = paymentRecordMapper.selectById(request.getPaymentId());
        if (payment == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "缴费记录不存在");
        }

        // 2. 检查是否已开具发票
        List<Invoice> existingInvoices = invoiceMapper.selectList(
                new LambdaQueryWrapper<Invoice>()
                        .eq(Invoice::getPaymentId, request.getPaymentId())
                        .in(Invoice::getStatus, InvoiceStatus.PENDING.getCode(), InvoiceStatus.ISSUED.getCode())
        );
        if (!existingInvoices.isEmpty()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该缴费记录已开具发票");
        }

        // 3. 验证专用发票必须有税号
        if (InvoiceType.SPECIAL.getCode().equals(request.getInvoiceType())) {
            if (request.getTaxNo() == null || request.getTaxNo().trim().isEmpty()) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "开具专用发票必须提供纳税人识别号");
            }
        }

        // 4. 创建发票记录
        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(generateInvoiceNo());
        invoice.setInvoiceCode(generateInvoiceCode());
        invoice.setPaymentId(payment.getId());
        invoice.setFeeId(payment.getFeeId());
        invoice.setStudentId(payment.getStudentId());
        invoice.setStudentName(payment.getStudentName());
        invoice.setAmount(payment.getPaymentAmount());
        invoice.setInvoiceType(request.getInvoiceType());
        invoice.setStatus(InvoiceStatus.ISSUED.getCode());
        invoice.setTitle(request.getTitle());
        invoice.setTaxNo(request.getTaxNo());
        invoice.setIssueTime(LocalDateTime.now());
        
        // ✅ 调用税务平台服务生成发票PDF（真实实现）
        String fileUrl = taxPlatformService.generateInvoicePdf(
                invoice.getInvoiceNo(),
                invoice.getInvoiceCode(),
                invoice.getTitle(),
                invoice.getTaxNo(),
                invoice.getAmount(),
                "学费缴纳" // 发票项目
        );
        invoice.setFileUrl(fileUrl);

        invoiceMapper.insert(invoice);

        log.info("电子发票开具成功, 发票号码: {}, 金额: {}", invoice.getInvoiceNo(), invoice.getAmount());
        return invoice;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean voidInvoice(Long invoiceId, String reason) {
        log.info("作废发票, 发票ID: {}, 原因: {}", invoiceId, reason);

        // 1. 查询发票
        Invoice invoice = invoiceMapper.selectById(invoiceId);
        if (invoice == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "发票不存在");
        }

        // 2. 验证状态
        if (invoice.getStatus().equals(InvoiceStatus.VOIDED.getCode())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该发票已作废");
        }

        // 3. 作废发票
        invoice.setStatus(InvoiceStatus.VOIDED.getCode());
        invoice.setVoidReason(reason);
        invoice.setVoidTime(LocalDateTime.now());

        int result = invoiceMapper.updateById(invoice);

        log.info("发票作废成功, 发票号码: {}", invoice.getInvoiceNo());
        return result > 0;
    }

    @Override
    public Page<Invoice> getInvoicePage(Integer current, Integer size, Long studentId, Integer status) {
        Page<Invoice> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Invoice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(studentId != null, Invoice::getStudentId, studentId)
                .eq(status != null, Invoice::getStatus, status)
                .orderByDesc(Invoice::getIssueTime);
        
        return invoiceMapper.selectPage(page, wrapper);
    }

    @Override
    public Invoice getInvoiceById(Long invoiceId) {
        return invoiceMapper.selectById(invoiceId);
    }

    @Override
    public String downloadInvoice(Long invoiceId) {
        Invoice invoice = invoiceMapper.selectById(invoiceId);
        if (invoice == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "发票不存在");
        }

        if (!invoice.getStatus().equals(InvoiceStatus.ISSUED.getCode())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "发票未开具或已作废，无法下载");
        }

        return invoice.getFileUrl();
    }

    @Override
    public String generateInvoiceNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 查询今天已开具的发票数量
        long count = invoiceMapper.selectCount(
                new LambdaQueryWrapper<Invoice>()
                        .likeRight(Invoice::getInvoiceNo, "INV" + dateStr)
        );
        
        // 生成6位序号
        String sequence = String.format("%06d", count + 1);
        
        return "INV" + dateStr + sequence;
    }

    @Override
    public String generateInvoiceCode() {
        // ✅ 调用税务平台服务申请真实发票代码
        log.info("向税务平台申请发票代码");
        return taxPlatformService.applyInvoiceCode();
    }

    @Override
    public List<Invoice> getInvoicesByStudentId(Long studentId) {
        return invoiceMapper.selectList(
                new LambdaQueryWrapper<Invoice>()
                        .eq(Invoice::getStudentId, studentId)
                        .orderByDesc(Invoice::getIssueTime)
        );
    }

    @Override
    public Invoice getInvoiceByPaymentId(Long paymentId) {
        List<Invoice> invoices = invoiceMapper.selectList(
                new LambdaQueryWrapper<Invoice>()
                        .eq(Invoice::getPaymentId, paymentId)
                        .orderByDesc(Invoice::getIssueTime)
        );
        
        return invoices.isEmpty() ? null : invoices.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Invoice reissueInvoice(Long oldInvoiceId, InvoiceRequestDTO request) {
        log.info("重新开具发票, 原发票ID: {}", oldInvoiceId);

        // 1. 作废原发票
        voidInvoice(oldInvoiceId, "重新开具发票");

        // 2. 开具新发票
        Invoice newInvoice = issueInvoice(request);

        log.info("重新开具发票成功, 新发票号码: {}", newInvoice.getInvoiceNo());
        return newInvoice;
    }
}
