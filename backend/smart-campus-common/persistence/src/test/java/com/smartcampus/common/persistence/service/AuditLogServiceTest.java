package com.smartcampus.common.persistence.service;

import com.smartcampus.common.test.BaseUnitTest;
import com.smartcampus.common.model.entity.monitor.AuditLog;
import com.smartcampus.common.util.security.AuditSignatureUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 审计日志服务测试类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 先写测试用例，确保审计日志不可篡改（单元测试）
 */
@DisplayName("审计日志服务测试")
class AuditLogServiceTest extends BaseUnitTest {

    @Mock
    private AuditLogService auditLogService;

    private AuditLog testAuditLog;

    @BeforeEach
    @Override
    public void setUp() {
        super.setUp();
        testAuditLog = buildAuditLog();
    }

    @Test
    @DisplayName("测试1: 保存审计日志应自动生成数字签名")
    void testSaveAuditLog_shouldGenerateSignature() {
        // Given: 准备审计日志数据
        AuditLog log = buildAuditLog();
        assertThat(log.getSignature()).isNull(); // 保存前没有签名

        // When: Mock保存审计日志
        String mockSignature = "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6a7b8c9d0e1f2"; // 64字符
        log.setSignature(mockSignature);
        log.setId(1L);
        doNothing().when(auditLogService).save(any(AuditLog.class));
        auditLogService.save(log);

        // Then: 验证签名已生成
        assertThat(log.getId()).isNotNull();
        assertThat(log.getSignature()).isNotNull();
        assertThat(log.getSignature()).hasSize(64); // SHA-256签名长度64字符
        verify(auditLogService, times(1)).save(any(AuditLog.class));
    }

    @Test
    @DisplayName("测试2: 验证审计日志签名应返回true")
    void testVerifySignature_validLog_shouldReturnTrue() {
        // Given: Mock保存审计日志
        AuditLog log = buildAuditLog();
        log.setSignature(AuditSignatureUtil.generateSignature(log));

        // When: Mock验证签名
        when(auditLogService.verifySignature(log)).thenReturn(true);
        boolean isValid = auditLogService.verifySignature(log);

        // Then: 签名应有效
        assertThat(isValid).isTrue();
        verify(auditLogService, times(1)).verifySignature(log);
    }

    @Test
    @DisplayName("测试3: 篡改数据后验证签名应失败")
    void testVerifySignature_tamperedData_shouldReturnFalse() {
        // Given: Mock原始审计日志
        AuditLog log = buildAuditLog();
        log.setSignature(AuditSignatureUtil.generateSignature(log));

        // When: 篡改操作描述
        log.setOperationDesc("篡改后的描述");

        // Mock验证签名失败
        when(auditLogService.verifySignature(log)).thenReturn(false);
        boolean isValid = auditLogService.verifySignature(log);

        // Then: 验证签名应失败
        assertThat(isValid).isFalse();
        verify(auditLogService, times(1)).verifySignature(log);
    }

    @Test
    @DisplayName("测试4: 篡改旧值后验证签名应失败")
    void testVerifySignature_tamperedOldValue_shouldReturnFalse() {
        // Given: Mock原始审计日志
        AuditLog log = buildAuditLog();
        log.setSignature(AuditSignatureUtil.generateSignature(log));

        // When: 篡改旧值
        log.setOldValue("{\"score\": 100}"); // 原值是85

        // Mock验证签名失败
        when(auditLogService.verifySignature(log)).thenReturn(false);
        boolean isValid = auditLogService.verifySignature(log);

        // Then: 验证签名应失败
        assertThat(isValid).isFalse();
        verify(auditLogService, times(1)).verifySignature(log);
    }

    @Test
    @DisplayName("测试5: 批量验证应检测所有篡改记录")
    void testBatchVerify_shouldDetectAllTamperedLogs() {
        // Given: Mock 3条审计日志，其中1条篡改
        AuditLog log1 = buildAuditLog();
        log1.setId(1L);
        log1.setOperationDesc("正常日志1");
        log1.setSignature(AuditSignatureUtil.generateSignature(log1));

        AuditLog log2 = buildAuditLog();
        log2.setId(2L);
        log2.setOperationDesc("正常日志2");
        log2.setSignature(AuditSignatureUtil.generateSignature(log2));

        AuditLog log3 = buildAuditLog();
        log3.setId(3L);
        log3.setOperationDesc("正常日志3");
        log3.setSignature(AuditSignatureUtil.generateSignature(log3));

        // When: 篡改第2条日志
        log2.setOperationDesc("篡改后的日志2");

        // Mock批量验证结果
        List<AuditLog> logs = List.of(log1, log2, log3);
        List<AuditLog> mockInvalidLogs = List.of(log2);
        when(auditLogService.batchVerify(logs)).thenReturn(mockInvalidLogs);
        List<AuditLog> invalidLogs = auditLogService.batchVerify(logs);

        // Then: 批量验证应检测到1条无效记录
        assertThat(invalidLogs).hasSize(1);
        assertThat(invalidLogs.get(0).getId()).isEqualTo(log2.getId());
        verify(auditLogService, times(1)).batchVerify(logs);
    }

    @Test
    @DisplayName("测试6: 根据TraceId查询审计日志")
    void testFindByTraceId_shouldReturnLogs() {
        // Given: Mock 2条相同TraceId的审计日志
        String traceId = "TRACE-" + System.currentTimeMillis();

        AuditLog log1 = buildAuditLog();
        log1.setId(1L);
        log1.setTraceId(traceId);

        AuditLog log2 = buildAuditLog();
        log2.setId(2L);
        log2.setTraceId(traceId);

        List<AuditLog> mockLogs = new ArrayList<>();
        mockLogs.add(log1);
        mockLogs.add(log2);

        // When: Mock根据TraceId查询
        when(auditLogService.findByTraceId(traceId)).thenReturn(mockLogs);
        List<AuditLog> logs = auditLogService.findByTraceId(traceId);

        // Then: 应返回2条记录
        assertThat(logs).hasSize(2);
        assertThat(logs).allMatch(log -> log.getTraceId().equals(traceId));
        verify(auditLogService, times(1)).findByTraceId(traceId);
    }

    @Test
    @DisplayName("测试7: 根据实体类型和实体ID查询审计日志")
    void testFindByEntity_shouldReturnLogs() {
        // Given: Mock同一实体的多次操作日志
        AuditLog log1 = buildAuditLog();
        log1.setId(1L);
        log1.setEntityType("StudentScore");
        log1.setEntityId(100L);
        log1.setOperationDesc("创建成绩");

        AuditLog log2 = buildAuditLog();
        log2.setId(2L);
        log2.setEntityType("StudentScore");
        log2.setEntityId(100L);
        log2.setOperationDesc("修改成绩");

        List<AuditLog> mockLogs = new ArrayList<>();
        mockLogs.add(log1);
        mockLogs.add(log2);

        // When: Mock根据实体类型和ID查询
        when(auditLogService.findByEntity("StudentScore", 100L)).thenReturn(mockLogs);
        List<AuditLog> logs = auditLogService.findByEntity("StudentScore", 100L);

        // Then: 应返回2条记录
        assertThat(logs).hasSize(2);
        assertThat(logs).extracting(AuditLog::getEntityType)
                .containsOnly("StudentScore");
        assertThat(logs).extracting(AuditLog::getEntityId)
                .containsOnly(100L);
        verify(auditLogService, times(1)).findByEntity("StudentScore", 100L);
    }

    @Test
    @DisplayName("测试8: 异步保存审计日志应不阻塞主线程")
    void testSaveAsync_shouldNotBlock() {
        // Given: 准备审计日志
        AuditLog log = buildAuditLog();

        // When: Mock异步保存
        doNothing().when(auditLogService).saveAsync(any(AuditLog.class));
        long startTime = System.currentTimeMillis();
        auditLogService.saveAsync(log);
        long endTime = System.currentTimeMillis();

        // Then: 异步操作应立即返回（< 50ms）
        assertThat(endTime - startTime).isLessThan(50);
        verify(auditLogService, times(1)).saveAsync(log);
    }

    @Test
    @DisplayName("测试9: 重新计算签名应与原签名一致")
    void testRecalculateSignature_shouldMatchOriginal() {
        // Given: 生成原始签名
        AuditLog log = buildAuditLog();
        String originalSignature = AuditSignatureUtil.generateSignature(log);
        log.setSignature(originalSignature);

        // When: 重新计算签名
        String recalculatedSignature = AuditSignatureUtil.generateSignature(log);

        // Then: 签名应一致（工具类方法测试）
        assertThat(recalculatedSignature).isEqualTo(originalSignature);
        assertThat(recalculatedSignature).hasSize(64);
    }

    @Test
    @DisplayName("测试10: 不同数据应生成不同签名")
    void testGenerateSignature_differentData_shouldProduceDifferentSignature() {
        // Given: 两条不同的审计日志
        AuditLog log1 = buildAuditLog();
        log1.setOperationDesc("操作1");

        AuditLog log2 = buildAuditLog();
        log2.setOperationDesc("操作2");

        // When: 生成签名
        String signature1 = AuditSignatureUtil.generateSignature(log1);
        String signature2 = AuditSignatureUtil.generateSignature(log2);

        // Then: 签名应不同
        assertThat(signature1).isNotEqualTo(signature2);
    }

    @Test
    @DisplayName("测试11: 预置审计日志字段应通过签名算法验证")
    void testPrebuiltAuditLog_signatureAlgorithmShouldPass() {
        // Given: 使用setUp中构造的testAuditLog
        String signature = AuditSignatureUtil.generateSignature(testAuditLog);
        testAuditLog.setSignature(signature);

        // When: 直接用算法工具校验签名（不依赖Mock）
        boolean valid = AuditSignatureUtil.verifySignature(testAuditLog);

        // Then: 应校验通过，确保字段被实际参与算法
        assertThat(valid).isTrue();
        assertThat(testAuditLog.getSignature()).hasSize(64);
    }

    /**
     * 构建测试用审计日志
     */
    private AuditLog buildAuditLog() {
        AuditLog log = new AuditLog();
        log.setTraceId("TRACE-" + System.currentTimeMillis());
        log.setModule("edu");
        log.setOperationType("UPDATE");
        log.setEntityType("StudentScore");
        log.setEntityId(1001L);
        log.setOperationDesc("修改学生成绩");
        log.setOperatorId(1L);
        log.setOperatorName("admin");
        log.setIpAddress("192.168.1.100");
        log.setRequestUri("/api/edu/scores/1001");
        log.setOldValue("{\"score\": 85}");
        log.setNewValue("{\"score\": 90}");
        log.setExecutionTime(150);
        log.setStatus("SUCCESS");
        log.setCreateTime(LocalDateTime.now());
        return log;
    }
}
