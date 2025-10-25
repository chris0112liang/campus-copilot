package com.smartcampus.system.service;

import com.smartcampus.system.ConfigCenterSqlTestBase;
import com.smartcampus.system.entity.SystemConfigAudit;
import com.smartcampus.system.mapper.SystemConfigAuditMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 配置审计服务测试
 *
 * <p>TDD测试用例：
 * <ul>
 *   <li>记录CREATE操作</li>
 *   <li>记录UPDATE操作</li>
 *   <li>记录DELETE操作</li>
 *   <li>记录ROLLBACK操作</li>
 *   <li>按配置ID查询审计记录</li>
 *   <li>按操作人查询审计记录</li>
 *   <li>按时间范围查询审计记录</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = ConfigCenterSqlTestBase.CONFIG_CENTER_SCHEMA_SQL)
@DisplayName("配置审计服务测试")
class SystemConfigAuditServiceTest extends ConfigCenterSqlTestBase {

    @Autowired
    private SystemConfigAuditService auditService;

    @Autowired
    private SystemConfigAuditMapper auditMapper;

    private Long testConfigId;
    private Long testOperatorId;
    private String testOperatorName;
    private String testIpAddress;
    private String testUserAgent;

    @BeforeEach
    public void setUp() {
        testConfigId = 1L;
        testOperatorId = 1L;
        testOperatorName = "admin";
        testIpAddress = "192.168.1.1";
        testUserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0";
    }

    @Test
    @DisplayName("记录CREATE操作 - 无旧值")
    void testRecordCreateOperation() {
        // Given
        String newValue = "new-value";
        String summary = "创建配置";

        // When
        auditService.recordAudit(testConfigId, "CREATE", null, newValue, 
            summary, testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // Then
        List<SystemConfigAudit> audits = auditMapper.selectByConfigId(testConfigId);
        assertEquals(1, audits.size(), "应有1条审计记录");

        SystemConfigAudit audit = audits.get(0);
        assertEquals(testConfigId, audit.getConfigId());
        assertEquals("CREATE", audit.getOperationType());
        assertNull(audit.getOldValue(), "CREATE操作不应有旧值");
        assertEquals(newValue, audit.getNewValue());
        assertEquals(summary, audit.getChangeSummary());
        assertEquals(testOperatorId, audit.getOperatorId());
        assertEquals(testOperatorName, audit.getOperatorName());
        assertEquals(testIpAddress, audit.getIpAddress());
        assertEquals(testUserAgent, audit.getUserAgent());
        assertNotNull(audit.getOperateTime());
    }

    @Test
    @DisplayName("记录UPDATE操作 - 有新旧值")
    void testRecordUpdateOperation() {
        // Given
        String oldValue = "old-value";
        String newValue = "new-value";
        String summary = "更新配置";

        // When
        auditService.recordAudit(testConfigId, "UPDATE", oldValue, newValue,
            summary, testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // Then
        List<SystemConfigAudit> audits = auditMapper.selectByConfigId(testConfigId);
        SystemConfigAudit audit = audits.get(0);

        assertEquals("UPDATE", audit.getOperationType());
        assertEquals(oldValue, audit.getOldValue());
        assertEquals(newValue, audit.getNewValue());
    }

    @Test
    @DisplayName("记录DELETE操作 - 只有旧值")
    void testRecordDeleteOperation() {
        // Given
        String oldValue = "deleted-value";
        String summary = "删除配置";

        // When
        auditService.recordAudit(testConfigId, "DELETE", oldValue, null,
            summary, testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // Then
        List<SystemConfigAudit> audits = auditMapper.selectByConfigId(testConfigId);
        SystemConfigAudit audit = audits.get(0);

        assertEquals("DELETE", audit.getOperationType());
        assertEquals(oldValue, audit.getOldValue());
        assertNull(audit.getNewValue(), "DELETE操作不应有新值");
    }

    @Test
    @DisplayName("记录ROLLBACK操作")
    void testRecordRollbackOperation() {
        // Given
        String oldValue = "current-value";
        String newValue = "rolled-back-value";
        String summary = "回滚到版本1";

        // When
        auditService.recordAudit(testConfigId, "ROLLBACK", oldValue, newValue,
            summary, testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // Then
        List<SystemConfigAudit> audits = auditMapper.selectByConfigId(testConfigId);
        SystemConfigAudit audit = audits.get(0);

        assertEquals("ROLLBACK", audit.getOperationType());
        assertEquals(oldValue, audit.getOldValue());
        assertEquals(newValue, audit.getNewValue());
    }

    @Test
    @DisplayName("按配置ID查询审计记录 - 按时间降序")
    void testGetAuditsByConfigId() throws InterruptedException {
        // Given - 创建3条审计记录
        auditService.recordAudit(testConfigId, "CREATE", null, "v1",
            "创建", testOperatorId, testOperatorName, testIpAddress, testUserAgent);
        
        Thread.sleep(10); // 确保时间戳不同

        auditService.recordAudit(testConfigId, "UPDATE", "v1", "v2",
            "更新", testOperatorId, testOperatorName, testIpAddress, testUserAgent);
        
        Thread.sleep(10); // 确保时间戳不同

        auditService.recordAudit(testConfigId, "UPDATE", "v2", "v3",
            "再次更新", testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // When
        List<SystemConfigAudit> audits = auditService.getAuditsByConfigId(testConfigId);

        // Then
        assertEquals(3, audits.size(), "应有3条审计记录");
        // 验证按时间降序（最新的在前）
        assertEquals("UPDATE", audits.get(0).getOperationType());
        assertEquals("v3", audits.get(0).getNewValue());
    }

    @Test
    @DisplayName("按操作人查询审计记录")
    void testGetAuditsByOperator() {
        // Given - 创建不同配置的审计记录
        auditService.recordAudit(1L, "CREATE", null, "value1",
            "创建配置1", testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        auditService.recordAudit(2L, "CREATE", null, "value2",
            "创建配置2", testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        auditService.recordAudit(3L, "CREATE", null, "value3",
            "创建配置3", 2L, "other", testIpAddress, testUserAgent);

        // When
        List<SystemConfigAudit> audits = auditService.getAuditsByOperator(testOperatorId);

        // Then
        assertEquals(2, audits.size(), "该操作人应有2条审计记录");
        assertTrue(audits.stream().allMatch(a -> a.getOperatorId().equals(testOperatorId)),
            "所有记录的操作人ID应匹配");
    }

    @Test
    @DisplayName("按时间范围查询审计记录")
    void testGetAuditsByTimeRange() {
        // Given
        LocalDateTime start = LocalDateTime.now().minusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(1);

        auditService.recordAudit(testConfigId, "CREATE", null, "value",
            "创建", testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        // When
        List<SystemConfigAudit> audits = auditService.getAuditsByTimeRange(start, end);

        // Then
        assertFalse(audits.isEmpty(), "时间范围内应有审计记录");
        assertTrue(audits.stream().allMatch(a ->
                !a.getOperateTime().isBefore(start) && !a.getOperateTime().isAfter(end)),
            "所有记录应在时间范围内");
    }

    @Test
    @DisplayName("查询不存在的配置ID - 返回空列表")
    void testGetAuditsForNonExistentConfig() {
        // When
        List<SystemConfigAudit> audits = auditService.getAuditsByConfigId(999L);

        // Then
        assertTrue(audits.isEmpty(), "不存在的配置ID应返回空列表");
    }

    @Test
    @DisplayName("记录审计时自动设置操作时间")
    void testAuditTimestamp() {
        // Given
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        // When
        auditService.recordAudit(testConfigId, "CREATE", null, "value",
            "创建", testOperatorId, testOperatorName, testIpAddress, testUserAgent);

        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        // Then
        List<SystemConfigAudit> audits = auditMapper.selectByConfigId(testConfigId);
        SystemConfigAudit audit = audits.get(0);

        assertTrue(audit.getOperateTime().isAfter(before), "操作时间应在记录前");
        assertTrue(audit.getOperateTime().isBefore(after), "操作时间应在记录后");
    }
}
