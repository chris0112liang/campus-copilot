package com.smartcampus.finance.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.finance.BaseTest;
import com.smartcampus.finance.entity.FinanceAuditLog;
import com.smartcampus.finance.enums.AuditOperationType;
import com.smartcampus.finance.mapper.FinanceAuditLogMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 财务审计日志服务测试类
 * TDD开发 - 测试优先
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("财务审计日志服务测试")
class FinanceAuditLogServiceImplTest extends BaseTest {

    @InjectMocks
    private FinanceAuditLogServiceImpl auditLogService;

    @Mock
    private FinanceAuditLogMapper auditLogMapper;

    @Test
    @DisplayName("记录审计日志-缴费操作")
    void testLogAudit_Payment_Success() {
        // Given
        when(auditLogMapper.insert(any(FinanceAuditLog.class))).thenReturn(1);

        // When
        auditLogService.logAudit(
                AuditOperationType.PAYMENT.getCode(),
                "payment_record",
                1001L,
                1L,
                "张三",
                "学生缴费",
                null,
                "{\"amount\": 5000.00}",
                "192.168.1.100"
        );

        // Then
        verify(auditLogMapper, times(1)).insert(any(FinanceAuditLog.class));
    }

    @Test
    @DisplayName("记录审计日志-退费操作")
    void testLogAudit_Refund_Success() {
        // Given
        when(auditLogMapper.insert(any(FinanceAuditLog.class))).thenReturn(1);

        // When
        auditLogService.logAudit(
                AuditOperationType.REFUND.getCode(),
                "finance_refund",
                2001L,
                2L,
                "李四",
                "退学退费",
                null,
                "{\"refundAmount\": 3000.00}",
                "192.168.1.101"
        );

        // Then
        verify(auditLogMapper, times(1)).insert(any(FinanceAuditLog.class));
    }

    @Test
    @DisplayName("记录审计日志-账单生成")
    void testLogAudit_BillGenerate_Success() {
        // Given
        when(auditLogMapper.insert(any(FinanceAuditLog.class))).thenReturn(1);

        // When
        auditLogService.logAudit(
                AuditOperationType.BILL_GENERATE.getCode(),
                "edu_student_fee",
                3001L,
                null,
                null,
                "批量生成学费账单",
                null,
                "{\"count\": 500}",
                "192.168.1.102"
        );

        // Then
        verify(auditLogMapper, times(1)).insert(any(FinanceAuditLog.class));
    }

    @Test
    @DisplayName("记录审计日志-发票开具")
    void testLogAudit_InvoiceIssue_Success() {
        // Given
        when(auditLogMapper.insert(any(FinanceAuditLog.class))).thenReturn(1);

        // When
        auditLogService.logAudit(
                AuditOperationType.INVOICE_ISSUE.getCode(),
                "finance_invoice",
                4001L,
                4L,
                "王五",
                "开具电子发票",
                null,
                "{\"invoiceNo\": \"INV2025011700001\"}",
                "192.168.1.103"
        );

        // Then
        verify(auditLogMapper, times(1)).insert(any(FinanceAuditLog.class));
    }

    @Test
    @DisplayName("查询审计日志-分页")
    void testGetAuditLogPage() {
        // Given
        Page<FinanceAuditLog> page = new Page<>(1, 10);
        FinanceAuditLog log1 = new FinanceAuditLog();
        log1.setOperationType(AuditOperationType.PAYMENT.getCode());
        log1.setOperationDesc("学生缴费");
        
        FinanceAuditLog log2 = new FinanceAuditLog();
        log2.setOperationType(AuditOperationType.REFUND.getCode());
        log2.setOperationDesc("退学退费");
        
        page.setRecords(Arrays.asList(log1, log2));
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<FinanceAuditLog> result = auditLogService.getAuditLogPage(1, 10, null, null, null, null);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getRecords()).hasSize(2);
        verify(auditLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询审计日志-按操作类型")
    void testGetAuditLogPage_ByOperationType() {
        // Given
        Page<FinanceAuditLog> page = new Page<>(1, 10);
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<FinanceAuditLog> result = auditLogService.getAuditLogPage(
                1, 10, AuditOperationType.PAYMENT.getCode(), null, null, null);

        // Then
        assertThat(result).isNotNull();
        verify(auditLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询审计日志-按操作人")
    void testGetAuditLogPage_ByOperator() {
        // Given
        Page<FinanceAuditLog> page = new Page<>(1, 10);
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        // When
        Page<FinanceAuditLog> result = auditLogService.getAuditLogPage(
                1, 10, null, 1001L, null, null);

        // Then
        assertThat(result).isNotNull();
        verify(auditLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询审计日志-按时间范围")
    void testGetAuditLogPage_ByDateRange() {
        // Given
        Page<FinanceAuditLog> page = new Page<>(1, 10);
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();

        // When
        Page<FinanceAuditLog> result = auditLogService.getAuditLogPage(
                1, 10, null, null, startTime, endTime);

        // Then
        assertThat(result).isNotNull();
        verify(auditLogMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("查询审计日志详情")
    void testGetAuditLogById() {
        // Given
        Long logId = 1L;
        FinanceAuditLog log = new FinanceAuditLog();
        log.setId(logId);
        log.setOperationType(AuditOperationType.PAYMENT.getCode());
        log.setOperationDesc("学生缴费");
        when(auditLogMapper.selectById(logId)).thenReturn(log);

        // When
        FinanceAuditLog result = auditLogService.getAuditLogById(logId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getOperationType()).isEqualTo(AuditOperationType.PAYMENT.getCode());
    }

    @Test
    @DisplayName("查询指定业务的审计日志")
    void testGetAuditLogsByBusiness() {
        // Given
        String tableName = "payment_record";
        Long businessId = 1001L;
        
        FinanceAuditLog log1 = new FinanceAuditLog();
        log1.setTableName(tableName);
        log1.setBusinessId(businessId);
        
        FinanceAuditLog log2 = new FinanceAuditLog();
        log2.setTableName(tableName);
        log2.setBusinessId(businessId);
        
        when(auditLogMapper.selectList(any())).thenReturn(Arrays.asList(log1, log2));

        // When
        var result = auditLogService.getAuditLogsByBusiness(tableName, businessId);

        // Then
        assertThat(result).hasSize(2);
        verify(auditLogMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("统计操作类型分布")
    void testGetOperationTypeStatistics() {
        // Given: Mock统计数据
        when(auditLogMapper.selectCount(any())).thenReturn(100L);

        // When
        var stats = auditLogService.getOperationTypeStatistics(
                LocalDateTime.now().minusDays(30), LocalDateTime.now());

        // Then
        assertThat(stats).isNotNull();
    }

    @Test
    @DisplayName("生成审计日志哈希值-数据完整性校验")
    void testGenerateLogHash() {
        // Given
        FinanceAuditLog log = new FinanceAuditLog();
        log.setOperationType(AuditOperationType.PAYMENT.getCode());
        log.setTableName("payment_record");
        log.setBusinessId(1001L);
        log.setOperationDesc("学生缴费");

        // When
        String hash = auditLogService.generateLogHash(log);

        // Then
        assertThat(hash).isNotEmpty();
        assertThat(hash).hasSize(64); // SHA-256 hash length
    }

    @Test
    @DisplayName("验证审计日志完整性")
    void testVerifyLogIntegrity() {
        // Given
        FinanceAuditLog log = new FinanceAuditLog();
        log.setId(1L);
        log.setOperationType(AuditOperationType.PAYMENT.getCode());
        log.setTableName("payment_record");
        log.setBusinessId(1001L);
        log.setOperationDesc("学生缴费");
        
        String originalHash = auditLogService.generateLogHash(log);
        log.setDataHash(originalHash);
        
        when(auditLogMapper.selectById(1L)).thenReturn(log);

        // When
        boolean isValid = auditLogService.verifyLogIntegrity(1L);

        // Then
        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("验证审计日志完整性-失败-数据被篡改")
    void testVerifyLogIntegrity_Fail_DataTampered() {
        // Given
        FinanceAuditLog log = new FinanceAuditLog();
        log.setId(2L);
        log.setOperationType(AuditOperationType.PAYMENT.getCode());
        log.setOperationDesc("学生缴费");
        log.setDataHash("original_hash");
        
        when(auditLogMapper.selectById(2L)).thenReturn(log);

        // When: 重新计算的hash与存储的不一致
        boolean isValid = auditLogService.verifyLogIntegrity(2L);

        // Then
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("导出审计日志")
    void testExportAuditLogs() {
        // Given
        FinanceAuditLog log1 = new FinanceAuditLog();
        log1.setOperationType(AuditOperationType.PAYMENT.getCode());
        
        FinanceAuditLog log2 = new FinanceAuditLog();
        log2.setOperationType(AuditOperationType.REFUND.getCode());
        
        when(auditLogMapper.selectList(any())).thenReturn(Arrays.asList(log1, log2));

        // When
        var exportData = auditLogService.exportAuditLogs(null, null, null, null);

        // Then
        assertThat(exportData).isNotNull();
        assertThat(exportData).hasSize(2);
    }
}
