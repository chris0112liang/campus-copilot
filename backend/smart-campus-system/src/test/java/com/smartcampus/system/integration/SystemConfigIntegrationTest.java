package com.smartcampus.system.integration;

import com.smartcampus.system.ConfigCenterSqlTestBase;
import com.smartcampus.system.entity.SystemConfig;
import com.smartcampus.system.entity.SystemConfigAudit;
import com.smartcampus.system.entity.SystemConfigVersion;
import com.smartcampus.system.service.SystemConfigAuditService;
import com.smartcampus.system.service.SystemConfigService;
import com.smartcampus.system.service.SystemConfigVersionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 系统配置集成测试
 * 
 * <p>端到端测试配置中心的完整功能流程
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = ConfigCenterSqlTestBase.CONFIG_CENTER_SCHEMA_SQL)
@DisplayName("系统配置集成测试")
class SystemConfigIntegrationTest extends ConfigCenterSqlTestBase {

    @Autowired
    private SystemConfigService configService;

    @Autowired
    private SystemConfigVersionService versionService;

    @Autowired
    private SystemConfigAuditService auditService;

    @Test
    @DisplayName("完整配置生命周期测试：创建 -> 查询 -> 更新 -> 回滚 -> 审计")
    void testFullConfigLifecycle() {
        // ========== 1. 创建配置 ==========
        SystemConfig config = new SystemConfig();
        config.setConfigKey("test.lifecycle.key");
        config.setConfigValue("value1");
        config.setConfigDesc("生命周期测试配置");
        config.setEnvironment("dev");
        config.setIsEncrypted(false);
        config.setIsHotReload(true);
        config.setConfigType("string");
        config.setStatus((short) 1);

        configService.createConfig(config, 1L, "admin", 
            "初始创建", "192.168.1.1", "Chrome");

        // 验证：配置已创建
        SystemConfig created = configService.getByKeyAndEnv("test.lifecycle.key", "dev");
        assertNotNull(created, "配置应该被创建");
        assertEquals("value1", created.getConfigValue());
        assertEquals(1, created.getVersion(), "初始版本应该是1");

        // ========== 2. 查询配置（验证缓存） ==========
        String value1 = configService.getConfigValue("test.lifecycle.key", "dev");
        assertEquals("value1", value1, "查询到的值应该正确");

        // ========== 3. 更新配置（验证热更新） ==========
        configService.updateConfig("test.lifecycle.key", "value2", "dev",
            1L, "admin", "更新测试", "192.168.1.1", "Chrome");

        // 验证：配置已更新
        SystemConfig updated = configService.getByKeyAndEnv("test.lifecycle.key", "dev");
        assertEquals("value2", updated.getConfigValue());
        assertEquals(2, updated.getVersion(), "版本应该递增到2");

        // 验证：热更新生效
        String value2 = configService.getConfigValue("test.lifecycle.key", "dev");
        assertEquals("value2", value2, "热更新后应该获取到新值");

        // ========== 4. 再次更新 ==========
        configService.updateConfig("test.lifecycle.key", "value3", "dev",
            1L, "admin", "再次更新", "192.168.1.1", "Chrome");

        String value3 = configService.getConfigValue("test.lifecycle.key", "dev");
        assertEquals("value3", value3);

        // ========== 5. 回滚到版本1 ==========
        versionService.rollbackToVersion(created.getConfigId(), 1, 1L, 
            "版本3有问题，回滚到版本1");

        // 验证：回滚成功
        String rolledBackValue = configService.getConfigValue("test.lifecycle.key", "dev");
        assertEquals("value1", rolledBackValue, "回滚后应该恢复到value1");

        SystemConfig rolledBack = configService.getByKeyAndEnv("test.lifecycle.key", "dev");
        assertEquals(4, rolledBack.getVersion(), "回滚后版本号应该递增（1->2->3->4）");

        // ========== 6. 验证版本历史 ==========
        List<SystemConfigVersion> versions = versionService.getVersionHistory(created.getConfigId());
        assertEquals(4, versions.size(), "应该有4个版本");

        // 验证版本顺序（降序）
        assertEquals(4, versions.get(0).getVersionNumber(), "最新版本在前");
        assertEquals(3, versions.get(1).getVersionNumber());
        assertEquals(2, versions.get(2).getVersionNumber());
        assertEquals(1, versions.get(3).getVersionNumber());

        // ========== 7. 验证审计记录 ==========
        List<SystemConfigAudit> audits = auditService.getAuditsByConfigId(created.getConfigId());
        assertTrue(audits.size() >= 4, "至少应该有4条审计记录");

        // 验证审计类型
        long createCount = audits.stream().filter(a -> "CREATE".equals(a.getOperationType())).count();
        long updateCount = audits.stream().filter(a -> "UPDATE".equals(a.getOperationType())).count();
        long rollbackCount = audits.stream().filter(a -> "ROLLBACK".equals(a.getOperationType())).count();

        assertEquals(1, createCount, "应该有1条CREATE记录");
        assertEquals(2, updateCount, "应该有2条UPDATE记录");
        assertEquals(1, rollbackCount, "应该有1条ROLLBACK记录");

        // 验证审计详情
        SystemConfigAudit createAudit = audits.stream()
            .filter(a -> "CREATE".equals(a.getOperationType()))
            .findFirst().orElse(null);
        assertNotNull(createAudit);
        assertNull(createAudit.getOldValue(), "CREATE操作不应该有旧值");
        assertNotNull(createAudit.getNewValue(), "CREATE操作应该有新值");
        assertEquals("admin", createAudit.getOperatorName());
    }

    @Test
    @DisplayName("加密配置测试：创建加密配置 -> 自动加密 -> 自动解密")
    void testEncryptedConfigFlow() {
        // ========== 1. 创建加密配置 ==========
        SystemConfig config = new SystemConfig();
        config.setConfigKey("db.password");
        config.setConfigValue("MySecretPassword123!");
        config.setConfigDesc("数据库密码");
        config.setEnvironment("prod");
        config.setIsEncrypted(true);  // 标记为加密
        config.setIsHotReload(false);
        config.setConfigType("string");
        config.setStatus((short) 1);

        configService.createConfig(config, 1L, "admin", 
            "创建数据库密码配置", "192.168.1.1", "Chrome");

        // ========== 2. 验证：数据库中的值已加密 ==========
        SystemConfig saved = configService.getByKeyAndEnv("db.password", "prod");
        assertNotNull(saved);
        assertNotEquals("MySecretPassword123!", saved.getConfigValue(), 
            "数据库中的值应该是加密的");
        assertTrue(saved.getConfigValue().startsWith("ENC("), 
            "加密值应该以ENC(开头");

        // ========== 3. 验证：读取时自动解密 ==========
        String decrypted = configService.getConfigValue("db.password", "prod");
        assertEquals("MySecretPassword123!", decrypted, 
            "读取时应该自动解密为明文");

        // ========== 4. 更新加密配置 ==========
        configService.updateConfig("db.password", "NewPassword456@", "prod",
            1L, "admin", "更新密码", "192.168.1.1", "Chrome");

        // 验证：新值也被加密
        SystemConfig updated = configService.getByKeyAndEnv("db.password", "prod");
        assertTrue(updated.getConfigValue().startsWith("ENC("));
        
        // 验证：读取新值时自动解密
        String newDecrypted = configService.getConfigValue("db.password", "prod");
        assertEquals("NewPassword456@", newDecrypted);
    }

    @Test
    @DisplayName("多环境隔离测试：dev/test/prod配置互不影响")
    void testMultiEnvironmentIsolation() {
        // ========== 1. 在不同环境创建同名配置 ==========
        String configKey = "api.url";

        // dev环境
        SystemConfig devConfig = new SystemConfig();
        devConfig.setConfigKey(configKey);
        devConfig.setConfigValue("http://localhost:8100");
        devConfig.setEnvironment("dev");
        devConfig.setIsEncrypted(false);
        devConfig.setIsHotReload(true);
        devConfig.setStatus((short) 1);
        configService.createConfig(devConfig, 1L, "admin", 
            "dev环境配置", "192.168.1.1", "Chrome");

        // test环境
        SystemConfig testConfig = new SystemConfig();
        testConfig.setConfigKey(configKey);
        testConfig.setConfigValue("https://test.example.com");
        testConfig.setEnvironment("test");
        testConfig.setIsEncrypted(false);
        testConfig.setIsHotReload(true);
        testConfig.setStatus((short) 1);
        configService.createConfig(testConfig, 1L, "admin", 
            "test环境配置", "192.168.1.1", "Chrome");

        // prod环境
        SystemConfig prodConfig = new SystemConfig();
        prodConfig.setConfigKey(configKey);
        prodConfig.setConfigValue("https://api.example.com");
        prodConfig.setEnvironment("prod");
        prodConfig.setIsEncrypted(false);
        prodConfig.setIsHotReload(true);
        prodConfig.setStatus((short) 1);
        configService.createConfig(prodConfig, 1L, "admin", 
            "prod环境配置", "192.168.1.1", "Chrome");

        // ========== 2. 验证：不同环境读取到不同的值 ==========
        String devValue = configService.getConfigValue(configKey, "dev");
        String testValue = configService.getConfigValue(configKey, "test");
        String prodValue = configService.getConfigValue(configKey, "prod");

        assertEquals("http://localhost:8100", devValue);
        assertEquals("https://test.example.com", testValue);
        assertEquals("https://api.example.com", prodValue);

        // ========== 3. 修改dev环境，不影响其他环境 ==========
        configService.updateConfig(configKey, "http://localhost:8200", "dev",
            1L, "admin", "修改dev端口", "192.168.1.1", "Chrome");

        // 验证：只有dev环境的值被修改
        assertEquals("http://localhost:8200", configService.getConfigValue(configKey, "dev"));
        assertEquals("https://test.example.com", configService.getConfigValue(configKey, "test"));
        assertEquals("https://api.example.com", configService.getConfigValue(configKey, "prod"));
    }

    @Test
    @DisplayName("缓存刷新测试：手动刷新后立即生效")
    void testCacheRefresh() {
        // ========== 1. 创建配置 ==========
        SystemConfig config = new SystemConfig();
        config.setConfigKey("cache.test.key");
        config.setConfigValue("value1");
        config.setEnvironment("prod");
        config.setIsEncrypted(false);
        config.setIsHotReload(true);
        config.setStatus((short) 1);

        configService.createConfig(config, 1L, "admin", 
            "缓存测试", "192.168.1.1", "Chrome");

        // ========== 2. 第一次查询（写入缓存） ==========
        String value1 = configService.getConfigValue("cache.test.key", "prod");
        assertEquals("value1", value1);

        // ========== 3. 更新配置（自动刷新缓存） ==========
        configService.updateConfig("cache.test.key", "value2", "prod",
            1L, "admin", "更新值", "192.168.1.1", "Chrome");

        // ========== 4. 验证：缓存已自动刷新 ==========
        String value2 = configService.getConfigValue("cache.test.key", "prod");
        assertEquals("value2", value2, "更新后应该立即获取到新值");

        // ========== 5. 手动刷新缓存 ==========
        configService.refreshCache("cache.test.key", "prod");

        // 验证：手动刷新后值仍然正确
        String value3 = configService.getConfigValue("cache.test.key", "prod");
        assertEquals("value2", value3);
    }

    @Test
    @DisplayName("版本回滚链式测试：v1->v2->v3 然后 v3->v1->v2")
    void testVersionRollbackChain() {
        // 创建配置
        SystemConfig config = new SystemConfig();
        config.setConfigKey("rollback.chain.key");
        config.setConfigValue("v1");
        config.setEnvironment("dev");
        config.setIsEncrypted(false);
        config.setIsHotReload(true);
        config.setStatus((short) 1);

        configService.createConfig(config, 1L, "admin", "v1", "192.168.1.1", "Chrome");
        SystemConfig created = configService.getByKeyAndEnv("rollback.chain.key", "dev");

        // v1 -> v2
        configService.updateConfig("rollback.chain.key", "v2", "dev",
            1L, "admin", "更新到v2", "192.168.1.1", "Chrome");

        // v2 -> v3
        configService.updateConfig("rollback.chain.key", "v3", "dev",
            1L, "admin", "更新到v3", "192.168.1.1", "Chrome");

        assertEquals("v3", configService.getConfigValue("rollback.chain.key", "dev"));

        // v3 -> v1（回滚）
        versionService.rollbackToVersion(created.getConfigId(), 1, 1L, "回滚到v1");
        assertEquals("v1", configService.getConfigValue("rollback.chain.key", "dev"));

        // v1 -> v2（回滚）
        versionService.rollbackToVersion(created.getConfigId(), 2, 1L, "回滚到v2");
        assertEquals("v2", configService.getConfigValue("rollback.chain.key", "dev"));

        // 验证版本历史
        List<SystemConfigVersion> versions = versionService.getVersionHistory(created.getConfigId());
        assertEquals(5, versions.size(), "应该有5个版本: v1, v2, v3, 回滚v1, 回滚v2");
    }
}
