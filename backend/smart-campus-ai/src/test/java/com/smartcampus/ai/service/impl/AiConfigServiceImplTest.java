package com.smartcampus.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.ai.BaseTest;
import com.smartcampus.ai.entity.AiConfig;
import com.smartcampus.ai.entity.AiConfigChangeHistory;
import com.smartcampus.ai.mapper.AiConfigChangeHistoryMapper;
import com.smartcampus.ai.mapper.AiConfigMapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.util.security.AesEncryptor;
import com.smartcampus.common.util.security.SecurityUtils;
import org.junit.jupiter.api.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AI配置服务测试类（TDD - 纯Mock单元测试）
 *
 * @author BaSui
 * @date 2025-10-16
 */
@SuppressWarnings("unchecked")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("AI配置服务测试")
class AiConfigServiceImplTest extends BaseTest {

    @InjectMocks
    private AiConfigServiceImpl configService;

    @Mock
    private AiConfigMapper configMapper;

    @Mock
    private AiConfigChangeHistoryMapper changeHistoryMapper;

    @Mock
    private AesEncryptor aesEncryptor;

    private AiConfig testConfig;
    private MockedStatic<SecurityUtils> securityUtilsMock;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类setUp方法
        
        // Mock SecurityUtils静态方法
        securityUtilsMock = mockStatic(SecurityUtils.class);
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);

        // 准备测试数据（BaSui说：id由MyBatis-Plus自动生成，测试时手动设置模拟数据库返回值）
        testConfig = AiConfig.builder()
                .configKey("test_api_key")
                .configValue("sk-test-key-12345678")
                .configType("secret")
                .configGroup("test")
                .description("测试API Key")
                .defaultValue("sk-default")
                .isSensitive((short) 1)
                .isEncrypted((short) 0)
                .status((short) 1)
                .environment("test")
                .version(1)
                .build();
        testConfig.setId(1L); // 模拟数据库返回的ID
    }

    @AfterEach
    public void tearDown() {
        // 关闭MockedStatic
        if (securityUtilsMock != null) {
            securityUtilsMock.close();
        }
    }

    // ==================== P0: CRUD 基本操作测试 ====================

    @Test
    @Order(1)
    @DisplayName("1.1 创建配置-成功")
    void testCreateConfig_Success() {
        // Given
        AiConfig config = AiConfig.builder()
                .configKey("test_config_value")
                .configValue("test-value-12345")
                .configType("string")
                .configGroup("provider")
                .description("Test Configuration")
                .isSensitive((short) 0)
                .build();

        when(configMapper.countByConfigKey("test_config_value", null)).thenReturn(0);
        when(configMapper.insert(any(AiConfig.class))).thenAnswer(invocation -> {
            AiConfig inserted = invocation.getArgument(0);
            inserted.setId(1001L);
            inserted.setVersion(1);
            return 1;
        });

        // When
        Long configId = configService.createConfig(config);

        // Then
        assertNotNull(configId);
        assertTrue(configId > 0);
        verify(configMapper, times(1)).insert(any(AiConfig.class));
    }

    @Test
    @Order(2)
    @DisplayName("1.2 创建配置-重复键失败")
    void testCreateConfig_DuplicateKey() {
        // Given
        AiConfig duplicateConfig = AiConfig.builder()
                .configKey("test_api_key")
                .configValue("different-value")
                .build();

        // Mock countByConfigKey返回1，表示配置键已存在
        when(configMapper.countByConfigKey("test_api_key", null)).thenReturn(1);

        // When & Then
        assertThrows(BusinessException.class, () -> {
            configService.createConfig(duplicateConfig);
        }, "创建重复配置键应抛出异常");
    }

    @Test
    @Order(3)
    @DisplayName("1.3 获取配置-根据键")
    void testGetConfig_ByKey() {
        // Given
        when(configMapper.selectByConfigKey("test_api_key")).thenReturn(testConfig);

        // When
        String configValue = configService.getConfig("test_api_key");

        // Then
        assertNotNull(configValue, "配置值不应为空");
        verify(configMapper, times(1)).selectByConfigKey("test_api_key");
    }

    @Test
    @Order(4)
    @DisplayName("1.4 获取配置-带默认值")
    void testGetConfig_WithDefaultValue() {
        // Given
        when(configMapper.selectByConfigKey("nonexistent_key")).thenReturn(null);

        // When
        String configValue = configService.getConfig("nonexistent_key", "default-value");

        // Then
        assertEquals("default-value", configValue);
    }

    @Test
    @Order(5)
    @DisplayName("1.5 更新配置-成功")
    void testUpdateConfig_Success() {
        // Given
        AiConfig updatedConfig = AiConfig.builder()
                .configKey("test_api_key")
                .configValue("new-value")
                .build();
        updatedConfig.setId(1L);  // BaSui: 必须设置ID，否则isConfigKeyExists会传null

        when(configMapper.countByConfigKey("test_api_key", 1L)).thenReturn(0);
        when(configMapper.selectById(1L)).thenReturn(testConfig);
        when(configMapper.updateById(any(AiConfig.class))).thenReturn(1);
        lenient().when(changeHistoryMapper.insert(any(AiConfigChangeHistory.class))).thenReturn(1);

        // When
        boolean result = configService.updateConfig(updatedConfig);

        // Then
        assertTrue(result, "更新应该成功");
        verify(configMapper, times(1)).updateById(any(AiConfig.class));
    }

    @Test
    @Order(6)
    @DisplayName("1.6 删除配置-成功")
    void testDeleteConfig_Success() {
        // Given
        when(configMapper.selectById(1L)).thenReturn(testConfig);
        when(configMapper.deleteById(1L)).thenReturn(1);

        // When
        boolean result = configService.deleteConfig(1L);

        // Then
        assertTrue(result, "删除应该成功");
        verify(configMapper, times(1)).deleteById(1L);
    }

    // ==================== P1: 配置列表查询测试 ====================

    @Test
    @Order(7)
    @DisplayName("2.1 列出所有配置")
    void testListConfigs() {
        // Given
        AiConfig config1 = AiConfig.builder().configKey("key1").build();
        config1.setId(1L);
        AiConfig config2 = AiConfig.builder().configKey("key2").build();
        config2.setId(2L);
        AiConfig config3 = AiConfig.builder().configKey("key3").build();
        config3.setId(3L);

        when(configMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(config1, config2, config3));

        // When
        List<AiConfig> configs = configService.listConfigs();

        // Then
        assertNotNull(configs);
        assertTrue(configs.size() >= 3, "配置数量应至少为3");
    }

    @Test
    @Order(8)
    @DisplayName("2.2 根据分组查询配置")
    void testListConfigsByGroup() {
        // Given
        AiConfig config1 = AiConfig.builder().configGroup("provider").build();
        config1.setId(1L);
        AiConfig config2 = AiConfig.builder().configGroup("provider").build();
        config2.setId(2L);

        when(configMapper.selectByConfigGroup("provider"))
                .thenReturn(Arrays.asList(config1, config2));

        // When
        List<AiConfig> configs = configService.listConfigsByGroup("provider");

        // Then
        assertNotNull(configs);
        assertEquals(2, configs.size(), "provider分组应该有2个配置");
    }

    @Test
    @Order(9)
    @DisplayName("2.3 根据环境查询配置")
    void testListConfigsByEnvironment() {
        // Given
        AiConfig devConfig = AiConfig.builder().environment("dev").build();
        devConfig.setId(1L);

        when(configMapper.selectByEnvironment("dev")).thenReturn(Arrays.asList(devConfig));

        // When
        List<AiConfig> configs = configService.listConfigsByEnvironment("dev");

        // Then
        assertNotNull(configs);
        assertTrue(configs.size() >= 1, "dev环境应该至少有1个配置");
    }

    // ==================== P2: 类型转换测试 ====================

    @Test
    @Order(10)
    @DisplayName("3.1 获取配置-Integer类型")
    void testGetConfigWithType_Integer() {
        // Given
        AiConfig intConfig = AiConfig.builder()
                .configKey("max_tokens")
                .configValue("4096")
                .configType("integer")
                .status((short) 1)
                .build();

        when(configMapper.selectByConfigKey("max_tokens")).thenReturn(intConfig);

        // When
        Integer value = configService.getConfig("max_tokens", Integer.class);

        // Then
        assertNotNull(value);
        assertEquals(4096, value);
    }

    @Test
    @Order(11)
    @DisplayName("3.2 获取配置-Boolean类型")
    void testGetConfigWithType_Boolean() {
        // Given
        AiConfig boolConfig = AiConfig.builder()
                .configKey("enable_cache")
                .configValue("true")
                .configType("boolean")
                .status((short) 1)
                .build();

        when(configMapper.selectByConfigKey("enable_cache")).thenReturn(boolConfig);

        // When
        Boolean value = configService.getConfig("enable_cache", Boolean.class);

        // Then
        assertNotNull(value);
        assertTrue(value);
    }

    // ==================== P3: 批量操作测试 ====================

    @Test
    @Order(12)
    @DisplayName("4.1 批量设置配置")
    void testBatchSetConfigs() {
        // Given
        Map<String, String> configs = new HashMap<>();
        configs.put("key1", "updated_value1");
        configs.put("key2", "updated_value2");

        AiConfig existing1 = AiConfig.builder().configKey("key1").configValue("old_value1").version(1).build();
        existing1.setId(1L);
        AiConfig existing2 = AiConfig.builder().configKey("key2").configValue("old_value2").version(1).build();
        existing2.setId(2L);

        when(configMapper.selectByConfigKey("key1")).thenReturn(existing1);
        when(configMapper.selectByConfigKey("key2")).thenReturn(existing2);
        when(configMapper.countByConfigKey("key1", 1L)).thenReturn(0);
        when(configMapper.countByConfigKey("key2", 2L)).thenReturn(0);
        when(configMapper.selectById(1L)).thenReturn(existing1);
        when(configMapper.selectById(2L)).thenReturn(existing2);
        when(configMapper.updateById(any(AiConfig.class))).thenReturn(1);
        lenient().when(changeHistoryMapper.insert(any(AiConfigChangeHistory.class))).thenReturn(1);

        // When
        boolean result = configService.batchSetConfigs(configs);

        // Then
        assertTrue(result);
        verify(configMapper, times(2)).updateById(any(AiConfig.class));
    }

    // ==================== P4: 配置验证测试 ====================

    @Test
    @Order(13)
    @DisplayName("5.1 验证配置值-有效")
    void testValidateConfigValue_Valid() {
        // Given
        String configKey = "temperature";
        String configValue = "0.7";

        AiConfig config = AiConfig.builder()
                .configKey(configKey)
                .configValue(configValue)
                .validationRules("range:0.0-1.0")
                .build();

        when(configMapper.selectByConfigKey(configKey)).thenReturn(config);

        // When
        Map<String, Object> result = configService.validateConfigValue(configKey, configValue);

        // Then
        assertNotNull(result);
        assertTrue((Boolean) result.getOrDefault("valid", false), "配置值应该是有效的");
    }

    // ==================== P5: 配置重置测试 ====================

    @Test
    @Order(14)
    @DisplayName("6.1 重置配置到默认值")
    void testResetConfigToDefault() {
        // Given
        AiConfig config = AiConfig.builder()
                .configKey("test_key")
                .configValue("custom-value")
                .defaultValue("default-value")
                .version(1)
                .build();

        when(configMapper.selectByConfigKey("test_key")).thenReturn(config);
        when(configMapper.updateById(any(AiConfig.class))).thenReturn(1);
        when(changeHistoryMapper.insert(any(AiConfigChangeHistory.class))).thenReturn(1);

        // When
        boolean result = configService.resetConfigToDefault("test_key");

        // Then
        assertTrue(result, "重置应该成功");
        verify(configMapper, times(1)).updateById(any(AiConfig.class));
    }

    // ==================== P6: 配置导入导出测试 ====================

    @Test
    @Order(15)
    @DisplayName("7.1 导出配置")
    void testExportConfigs() {
        // Given
        AiConfig config1 = AiConfig.builder().configKey("key1").configValue("value1").build();
        config1.setId(1L);
        AiConfig config2 = AiConfig.builder().configKey("key2").configValue("value2").build();
        config2.setId(2L);

        when(configMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(config1, config2));

        // When
        Map<String, Object> exported = configService.exportConfigs(null);

        // Then
        assertNotNull(exported);
        // exportConfigs返回Map<String, Object>，其中configs是Map<String, Object>
        Map<String, Object> configs = (Map<String, Object>) exported.get("configs");
        assertNotNull(configs);
        assertTrue(configs.size() >= 2, "导出的配置数量应至少为2");
    }

    // ==================== P7: 敏感配置测试 ====================

    @Test
    @Order(16)
    @DisplayName("8.1 敏感配置脱敏")
    void testSensitiveConfigMasking() {
        // Given
        AiConfig sensitiveConfig = AiConfig.builder()
                .configKey("api_key_sensitive")
                .configValue("sk-1234567890abcdef")
                .isSensitive((short) 1)
                .build();

        when(configMapper.countByConfigKey("api_key_sensitive", null)).thenReturn(0);
        when(configMapper.insert(any(AiConfig.class))).thenAnswer(invocation -> {
            AiConfig inserted = invocation.getArgument(0);
            inserted.setId(100L);
            return 1;
        });
        when(aesEncryptor.encrypt("sk-1234567890abcdef")).thenReturn("encrypted_value");

        // When
        Long configId = configService.createConfig(sensitiveConfig);

        // Then
        assertNotNull(configId);
        verify(configMapper, times(1)).insert(any(AiConfig.class));
    }

    // ==================== P8: 只读配置保护测试 ====================

    @Test
    @Order(17)
    @DisplayName("9.1 只读配置保护")
    void testReadonlyConfigProtection() {
        // Given
        AiConfig readonlyConfig = AiConfig.builder()
                .configKey("readonly_key")
                .configValue("readonly-value")
                .isReadonly((short) 1)
                .version(1)
                .build();

        AiConfig updatedConfig = AiConfig.builder()
                .configKey("readonly_key")
                .configValue("new-value")
                .isReadonly((short) 1)
                .version(1)
                .build();
        updatedConfig.setId(1L);  // BaSui: 必须设置ID

        when(configMapper.countByConfigKey("readonly_key", 1L)).thenReturn(0);
        when(configMapper.selectById(1L)).thenReturn(readonlyConfig);
        lenient().when(configMapper.updateById(any(AiConfig.class))).thenReturn(1);
        lenient().when(changeHistoryMapper.insert(any(AiConfigChangeHistory.class))).thenReturn(1);

        // When & Then: 期望抛出异常（只读配置不能修改）
        BusinessException exception = assertThrows(BusinessException.class,
                () -> configService.updateConfig(updatedConfig),
                "只读配置应该抛出异常");

        // 验证异常消息
        assertTrue(exception.getMessage().contains("只读配置不能修改"),
                "异常消息应该包含'只读配置不能修改'");
        
        // 验证updateById没有被调用（因为在检查时就抛异常了）
        verify(configMapper, never()).updateById(any(AiConfig.class));
    }

    // ==================== P9: 配置版本管理测试 ====================

    @Test
    @Order(18)
    @DisplayName("10.1 配置版本管理")
    void testConfigVersionManagement() {
        // Given
        AiConfig original = AiConfig.builder()
                .configKey("versioned_key")
                .configValue("value-v1")
                .version(1)
                .build();

        AiConfig updated = AiConfig.builder()
                .configKey("versioned_key")
                .configValue("value-v2")
                .version(1)
                .build();
        updated.setId(1L);  // BaSui: 必须设置ID

        when(configMapper.countByConfigKey("versioned_key", 1L)).thenReturn(0);
        when(configMapper.selectById(1L)).thenReturn(original);
        when(configMapper.updateById(any(AiConfig.class))).thenReturn(1);
        lenient().when(changeHistoryMapper.insert(any(AiConfigChangeHistory.class))).thenReturn(1);

        // When
        boolean result = configService.updateConfig(updated);

        // Then
        assertTrue(result);
        verify(configMapper, times(1)).updateById(any(AiConfig.class));
    }
}
