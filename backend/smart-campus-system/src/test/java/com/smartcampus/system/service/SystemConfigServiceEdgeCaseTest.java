package com.smartcampus.system.service;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.system.ConfigCenterSqlTestBase;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.entity.SystemConfigAudit;
import com.smartcampus.system.entity.SystemConfigVersion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.transaction.TestTransaction;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 配置中心服务异常与并发场景测试。
 *
 * <p>覆盖以下场景：
 * <ul>
 *     <li>不存在的配置访问</li>
 *     <li>重复创建配置</li>
 *     <li>并发更新的版本自增与审计记录</li>
 *     <li>回滚到不存在的版本</li>
 * </ul>
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = ConfigCenterSqlTestBase.CONFIG_CENTER_SCHEMA_SQL)
@DisplayName("配置中心服务异常与并发场景测试")
class SystemConfigServiceEdgeCaseTest extends ConfigCenterSqlTestBase {

    private static final Long OPERATOR_ID = 1L;
    private static final String OPERATOR_NAME = "admin";
    private static final String OPERATOR_IP = "127.0.0.1";
    private static final String USER_AGENT = "JUnit";

    @Autowired
    private SystemConfigService configService;

    @Autowired
    private SystemConfigVersionService versionService;

    @Autowired
    private SystemConfigAuditService auditService;

    @Test
    @DisplayName("获取不存在的配置应抛出业务异常")
    void testGetConfigValueNotFoundThrowsException() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
            configService.getConfigValue("missing.config", "dev"));

        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode(), "应返回404错误码");
        assertTrue(ex.getMessage().contains("配置不存在"), "错误信息应提示配置不存在");
    }

    @Test
    @DisplayName("重复创建配置应抛出业务异常")
    void testCreateDuplicateConfigThrowsException() {
        SystemConfig config = buildConfig("duplicate.config.key", "dev", "v1");
        configService.createConfig(config, OPERATOR_ID, OPERATOR_NAME,
            "初始化配置", OPERATOR_IP, USER_AGENT);

        SystemConfig duplicate = buildConfig("duplicate.config.key", "dev", "v2");
        BusinessException ex = assertThrows(BusinessException.class, () ->
            configService.createConfig(duplicate, OPERATOR_ID, OPERATOR_NAME,
                "重复创建", OPERATOR_IP, USER_AGENT));

        assertEquals(ErrorCode.BUSINESS_ERROR.getCode(), ex.getCode(), "应提示业务错误");
        assertTrue(ex.getMessage().contains("配置已存在"), "错误信息应包含配置已存在");
    }

    @Test
    @DisplayName("并发更新应保证版本递增且审计、版本快照完整")
    void testConcurrentUpdatesMaintainVersionMonotonicity() throws Exception {
        SystemConfig config = buildConfig("concurrent.config.key", "dev", "v1");
        configService.createConfig(config, OPERATOR_ID, OPERATOR_NAME,
            "初次创建", OPERATOR_IP, USER_AGENT);

        Long configId = config.getConfigId();

        TestTransaction.flagForCommit();
        TestTransaction.end();

        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        java.util.concurrent.Future<?> future1 = executor.submit(() -> {
            awaitLatch(startLatch);
            configService.updateConfig("concurrent.config.key", "v2", "dev",
                OPERATOR_ID, OPERATOR_NAME, "并发更新-1", OPERATOR_IP, USER_AGENT);
        });

        java.util.concurrent.Future<?> future2 = executor.submit(() -> {
            awaitLatch(startLatch);
            configService.updateConfig("concurrent.config.key", "v3", "dev",
                OPERATOR_ID, OPERATOR_NAME, "并发更新-2", OPERATOR_IP, USER_AGENT);
        });

        startLatch.countDown();

        assertDoesNotThrow(() -> future1.get(5, TimeUnit.SECONDS), "第一次更新不应异常");
        assertDoesNotThrow(() -> future2.get(5, TimeUnit.SECONDS), "第二次更新不应异常");

        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "并发更新应在超时前完成");

        SystemConfig latest = configService.getByKeyAndEnv("concurrent.config.key", "dev");
        assertNotNull(latest);
        assertEquals(3, latest.getVersion(), "版本号应自增至3");

        String latestValue = configService.getConfigValue("concurrent.config.key", "dev");
        assertTrue("v2".equals(latestValue) || "v3".equals(latestValue),
            "最终值应为并发更新之一");

        List<SystemConfigVersion> versions = versionService.getVersionHistory(configId);
        assertEquals(3, versions.size(), "应存在三个版本快照");
        assertEquals(3, versions.get(0).getVersionNumber(), "最新版本快照应为3");
        assertEquals(2, versions.get(1).getVersionNumber(), "次新版应为2");
        assertEquals(1, versions.get(2).getVersionNumber(), "初始版本应为1");

        List<SystemConfigAudit> audits = auditService.getAuditsByConfigId(configId);
        long updateCount = audits.stream()
            .filter(a -> "UPDATE".equals(a.getOperationType()))
            .count();
        assertEquals(2, updateCount, "应记录两次更新审计");
    }

    @Test
    @DisplayName("回滚至不存在的版本应抛出业务异常")
    void testRollbackNonexistentVersionThrowsException() {
        SystemConfig config = buildConfig("rollback.missing.version", "dev", "v1");
        configService.createConfig(config, OPERATOR_ID, OPERATOR_NAME,
            "创建配置供回滚测试", OPERATOR_IP, USER_AGENT);

        SystemConfig created = configService.getByKeyAndEnv("rollback.missing.version", "dev");
        assertNotNull(created);

        BusinessException ex = assertThrows(BusinessException.class, () ->
            versionService.rollbackToVersion(created.getConfigId(), 99, OPERATOR_ID,
                "无效回滚"));

        assertEquals(ErrorCode.NOT_FOUND.getCode(), ex.getCode(), "应返回版本不存在错误码");
        assertTrue(ex.getMessage().contains("版本不存在"), "错误信息应提示版本不存在");
    }

    private static SystemConfig buildConfig(String key, String environment, String value) {
        SystemConfig config = new SystemConfig();
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setConfigDesc("单元测试专用配置");
        config.setEnvironment(environment);
        config.setIsEncrypted(false);
        config.setIsHotReload(true);
        config.setConfigType("string");
        config.setStatus((short) 1);
        return config;
    }

    private static void awaitLatch(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("并发测试被中断");
        }
    }
}
