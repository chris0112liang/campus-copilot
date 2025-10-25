package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.dto.InvoiceRequestDTO;
import com.smartcampus.finance.entity.Invoice;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.enums.InvoiceStatus;
import com.smartcampus.finance.enums.InvoiceType;
import com.smartcampus.finance.integration.TaxPlatformService;
import com.smartcampus.finance.mapper.InvoiceMapper;
import com.smartcampus.finance.mapper.PaymentRecordMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 电子发票服务测试类
 * TDD开发 - 测试优先
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("电子发票服务测试")
class InvoiceServiceImplTest extends BaseTest {

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    @Mock
    private InvoiceMapper invoiceMapper;

    @Mock
    private PaymentRecordMapper paymentRecordMapper;
    
    @Mock
    private TaxPlatformService taxPlatformService;

    @Test
    @DisplayName("开具电子发票-成功")
    void testIssueInvoice_Success() {
        // Given
        InvoiceRequestDTO request = new InvoiceRequestDTO();
        request.setPaymentId(1001L);
        request.setTitle("北京大学");
        request.setTaxNo("91110000000000000X");
        request.setInvoiceType(InvoiceType.ORDINARY.getCode());

        PaymentRecord payment = new PaymentRecord();
        payment.setId(1001L);
        payment.setStudentId(1L);
        payment.setStudentName("张三");
        payment.setPaymentAmount(new BigDecimal("5000.00"));
        payment.setFeeId(100L);
        
        when(paymentRecordMapper.selectById(1001L)).thenReturn(payment);
        when(invoiceMapper.selectList(any())).thenReturn(Arrays.asList()); // 未开过发票
        when(invoiceMapper.insert(any(Invoice.class))).thenReturn(1);
        
        // ✅ Mock税务平台服务
        when(taxPlatformService.applyInvoiceCode()).thenReturn("123456789012");
        when(taxPlatformService.generateInvoicePdf(any(), any(), any(), any(), any(), any()))
                .thenReturn("https://cdn.smartcampus.com/invoices/INV20250123000001.pdf");

        // When
        Invoice invoice = invoiceService.issueInvoice(request);

        // Then
        assertThat(invoice).isNotNull();
        assertThat(invoice.getInvoiceNo()).startsWith("INV");
        assertThat(invoice.getPaymentId()).isEqualTo(1001L);
        assertThat(invoice.getAmount()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.ISSUED.getCode());
        assertThat(invoice.getTitle()).isEqualTo("北京大学");
        
        verify(invoiceMapper, times(1)).insert(any(Invoice.class));
    }

    @Test
    @DisplayName("开具电子发票-失败-缴费记录不存在")
    void testIssueInvoice_Fail_PaymentNotExist() {
        // Given
        InvoiceRequestDTO request = new InvoiceRequestDTO();
        request.setPaymentId(9999L);
        request.setTitle("北京大学");
        
        when(paymentRecordMapper.selectById(9999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> invoiceService.issueInvoice(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("缴费记录不存在");
    }

    @Test
    @DisplayName("开具电子发票-失败-已开过发票")
    void testIssueInvoice_Fail_AlreadyIssued() {
        // Given
        InvoiceRequestDTO request = new InvoiceRequestDTO();
        request.setPaymentId(1001L);
        request.setTitle("北京大学");
        
        PaymentRecord payment = new PaymentRecord();
        payment.setId(1001L);
        payment.setPaymentAmount(new BigDecimal("5000.00"));
        
        Invoice existingInvoice = new Invoice();
        existingInvoice.setPaymentId(1001L);
        existingInvoice.setStatus(InvoiceStatus.ISSUED.getCode());
        
        when(paymentRecordMapper.selectById(1001L)).thenReturn(payment);
        when(invoiceMapper.selectList(any())).thenReturn(Arrays.asList(existingInvoice));

        // When & Then
        assertThatThrownBy(() -> invoiceService.issueInvoice(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("该缴费记录已开具发票");
    }

    @Test
    @DisplayName("作废发票-成功")
    void testVoidInvoice_Success() {
        // Given
        Long invoiceId = 1L;
        String reason = "金额错误，需要重新开具";
        
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStatus(InvoiceStatus.ISSUED.getCode());
        invoice.setInvoiceNo("INV20250117000001");
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(invoice);
        when(invoiceMapper.updateById(any(Invoice.class))).thenReturn(1);

        // When
        boolean result = invoiceService.voidInvoice(invoiceId, reason);

        // Then
        assertThat(result).isTrue();
        verify(invoiceMapper, times(1)).updateById(any(Invoice.class));
    }

    @Test
    @DisplayName("作废发票-失败-发票不存在")
    void testVoidInvoice_Fail_NotExist() {
        // Given
        Long invoiceId = 999L;
        String reason = "作废原因";
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> invoiceService.voidInvoice(invoiceId, reason))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("发票不存在");
    }

    @Test
    @DisplayName("作废发票-失败-已作废的发票不能重复作废")
    void testVoidInvoice_Fail_AlreadyVoided() {
        // Given
        Long invoiceId = 2L;
        String reason = "作废原因";
        
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStatus(InvoiceStatus.VOIDED.getCode()); // 已作废
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(invoice);

        // When & Then
        assertThatThrownBy(() -> invoiceService.voidInvoice(invoiceId, reason))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("该发票已作废");
    }

    @Test
    @DisplayName("查询发票列表-分页")
    void testGetInvoicePage() {
        // Given
        Page<Invoice> page = new Page<>(1, 10);
        when(invoiceMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<Invoice> result = invoiceService.getInvoicePage(1, 10, null, null);

        // Then
        assertThat(result).isNotNull();
        verify(invoiceMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询发票列表-按学生ID")
    void testGetInvoicePage_ByStudentId() {
        // Given
        Long studentId = 1001L;
        Page<Invoice> page = new Page<>(1, 10);
        when(invoiceMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<Invoice> result = invoiceService.getInvoicePage(1, 10, studentId, null);

        // Then
        assertThat(result).isNotNull();
        verify(invoiceMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询发票详情")
    void testGetInvoiceById() {
        // Given
        Long invoiceId = 1L;
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setInvoiceNo("INV20250117000001");
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(invoice);

        // When
        Invoice result = invoiceService.getInvoiceById(invoiceId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getInvoiceNo()).isEqualTo("INV20250117000001");
    }

    @Test
    @DisplayName("下载发票-成功")
    void testDownloadInvoice_Success() {
        // Given
        Long invoiceId = 1L;
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStatus(InvoiceStatus.ISSUED.getCode());
        invoice.setFileUrl("https://cdn.example.com/invoices/INV20250117000001.pdf");
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(invoice);

        // When
        String fileUrl = invoiceService.downloadInvoice(invoiceId);

        // Then
        assertThat(fileUrl).isNotEmpty();
        assertThat(fileUrl).contains("INV20250117000001.pdf");
    }

    @Test
    @DisplayName("下载发票-失败-发票未开具")
    void testDownloadInvoice_Fail_NotIssued() {
        // Given
        Long invoiceId = 2L;
        Invoice invoice = new Invoice();
        invoice.setId(invoiceId);
        invoice.setStatus(InvoiceStatus.PENDING.getCode()); // 未开具
        
        when(invoiceMapper.selectById(invoiceId)).thenReturn(invoice);

        // When & Then
        assertThatThrownBy(() -> invoiceService.downloadInvoice(invoiceId))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("发票未开具");
    }

    @Test
    @DisplayName("生成发票编号-格式正确")
    void testGenerateInvoiceNo() {
        // Given
        when(invoiceMapper.selectCount(any())).thenReturn(5L);

        // When
        String invoiceNo = invoiceService.generateInvoiceNo();

        // Then
        assertThat(invoiceNo).startsWith("INV");
        assertThat(invoiceNo).hasSize(17); // INV + 8位日期 + 6位序号
    }

    @Test
    @DisplayName("生成发票代码-格式正确")
    void testGenerateInvoiceCode() {
        // Given - ✅ Mock税务平台服务
        when(taxPlatformService.applyInvoiceCode()).thenReturn("123456789012");
        
        // When
        String invoiceCode = invoiceService.generateInvoiceCode();

        // Then
        assertThat(invoiceCode).hasSize(12); // 12位发票代码
        assertThat(invoiceCode).matches("\\d{12}");
        verify(taxPlatformService, times(1)).applyInvoiceCode();
    }

    @Test
    @DisplayName("查询学生的所有发票")
    void testGetInvoicesByStudentId() {
        // Given
        Long studentId = 1001L;
        Invoice invoice1 = new Invoice();
        invoice1.setStudentId(studentId);
        
        Invoice invoice2 = new Invoice();
        invoice2.setStudentId(studentId);
        
        when(invoiceMapper.selectList(any())).thenReturn(Arrays.asList(invoice1, invoice2));

        // When
        var invoices = invoiceService.getInvoicesByStudentId(studentId);

        // Then
        assertThat(invoices).hasSize(2);
        verify(invoiceMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("查询缴费记录的发票")
    void testGetInvoiceByPaymentId() {
        // Given
        Long paymentId = 1001L;
        Invoice invoice = new Invoice();
        invoice.setPaymentId(paymentId);
        invoice.setInvoiceNo("INV20250117000001");
        
        when(invoiceMapper.selectList(any())).thenReturn(Arrays.asList(invoice));

        // When
        Invoice result = invoiceService.getInvoiceByPaymentId(paymentId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getPaymentId()).isEqualTo(paymentId);
    }

    @Test
    @DisplayName("重新开具发票-原发票作废后重开")
    void testReissueInvoice_Success() {
        // Given
        Long oldInvoiceId = 1L;
        InvoiceRequestDTO request = new InvoiceRequestDTO();
        request.setPaymentId(1001L);
        request.setTitle("北京大学");
        request.setTaxNo("91110000000000000X");
        
        // 原发票
        Invoice oldInvoice = new Invoice();
        oldInvoice.setId(oldInvoiceId);
        oldInvoice.setStatus(InvoiceStatus.ISSUED.getCode());
        oldInvoice.setPaymentId(1001L);
        
        // 缴费记录
        PaymentRecord payment = new PaymentRecord();
        payment.setId(1001L);
        payment.setStudentId(1L);
        payment.setStudentName("张三");
        payment.setPaymentAmount(new BigDecimal("5000.00"));
        
        when(invoiceMapper.selectById(oldInvoiceId)).thenReturn(oldInvoice);
        when(invoiceMapper.updateById(any(Invoice.class))).thenReturn(1);
        when(paymentRecordMapper.selectById(1001L)).thenReturn(payment);
        when(invoiceMapper.selectList(any())).thenReturn(Arrays.asList()); // 作废后查询为空
        when(invoiceMapper.insert(any(Invoice.class))).thenReturn(1);
        
        // ✅ Mock税务平台服务
        when(taxPlatformService.applyInvoiceCode()).thenReturn("123456789012");
        when(taxPlatformService.generateInvoicePdf(any(), any(), any(), any(), any(), any()))
                .thenReturn("https://cdn.smartcampus.com/invoices/INV20250123000001.pdf");

        // When
        Invoice newInvoice = invoiceService.reissueInvoice(oldInvoiceId, request);

        // Then
        assertThat(newInvoice).isNotNull();
        assertThat(newInvoice.getInvoiceNo()).startsWith("INV");
        verify(invoiceMapper, times(1)).updateById(any(Invoice.class)); // 作废原发票
        verify(invoiceMapper, times(1)).insert(any(Invoice.class)); // 开具新发票
    }
}
