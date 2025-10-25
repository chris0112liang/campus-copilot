package com.smartcampus.notice.factory;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.notice.entity.MailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MailSenderFactory 单元测试 - TDD方式
 * <p>测试多邮箱配置的动态创建和缓存机制</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
class MailSenderFactoryTest extends BaseTest {

    private MailSenderFactory factory;

    @BeforeEach
    public void setUp() {
        super.setUp();
        factory = new MailSenderFactory();
    }

    /**
     * 测试：根据邮箱配置创建JavaMailSender实例
     */
    @Test
    void testCreateMailSender_shouldCreateNewInstance() {
        // given - 创建QQ邮箱配置
        MailConfig config = createTestMailConfig(
            1L,
            "QQ邮箱",
            "smtp.qq.com",
            587,
            "test@qq.com",
            "password123",
            "notice"
        );

        // when
        JavaMailSender mailSender = factory.createMailSender(config);

        // then
        assertNotNull(mailSender, "应该成功创建JavaMailSender实例");
        assertTrue(mailSender instanceof JavaMailSenderImpl, "应该返回JavaMailSenderImpl类型");
        
        JavaMailSenderImpl impl = (JavaMailSenderImpl) mailSender;
        assertEquals("smtp.qq.com", impl.getHost(), "SMTP主机应该匹配");
        assertEquals(587, impl.getPort(), "端口应该匹配");
        assertEquals("test@qq.com", impl.getUsername(), "用户名应该匹配");
        assertEquals("password123", impl.getPassword(), "密码应该匹配");
    }

    /**
     * 测试：相同配置ID应该返回缓存的实例
     */
    @Test
    void testGetMailSender_shouldReturnCachedInstance() {
        // given
        MailConfig config = createTestMailConfig(
            1L, "QQ邮箱", "smtp.qq.com", 587, "test@qq.com", "password123", "notice"
        );

        // when - 第一次获取
        JavaMailSender sender1 = factory.getMailSender(config);
        // 再次获取
        JavaMailSender sender2 = factory.getMailSender(config);

        // then - 应该返回同一个实例（缓存生效）
        assertNotNull(sender1, "第一次获取应该成功");
        assertNotNull(sender2, "第二次获取应该成功");
        assertSame(sender1, sender2, "相同配置ID应该返回缓存的实例");
    }

    /**
     * 测试：不同配置ID应该创建不同的实例
     */
    @Test
    void testGetMailSender_differentConfigsShouldCreateDifferentInstances() {
        // given - 两个不同的邮箱配置
        MailConfig qqConfig = createTestMailConfig(
            1L, "QQ邮箱", "smtp.qq.com", 587, "test@qq.com", "password123", "notice"
        );
        MailConfig gmailConfig = createTestMailConfig(
            2L, "Gmail", "smtp.gmail.com", 587, "test@gmail.com", "password456", "finance"
        );

        // when
        JavaMailSender qqSender = factory.getMailSender(qqConfig);
        JavaMailSender gmailSender = factory.getMailSender(gmailConfig);

        // then
        assertNotNull(qqSender, "QQ邮箱Sender应该创建成功");
        assertNotNull(gmailSender, "Gmail Sender应该创建成功");
        assertNotSame(qqSender, gmailSender, "不同配置应该创建不同的实例");
    }

    /**
     * 测试：清除指定配置的缓存
     */
    @Test
    void testEvictCache_shouldRemoveCachedInstance() {
        // given
        MailConfig config = createTestMailConfig(
            1L, "QQ邮箱", "smtp.qq.com", 587, "test@qq.com", "password123", "notice"
        );
        JavaMailSender sender1 = factory.getMailSender(config);

        // when - 清除缓存
        factory.evictCache(1L);
        // 再次获取
        JavaMailSender sender2 = factory.getMailSender(config);

        // then - 应该创建新的实例
        assertNotNull(sender1, "清除前的实例应该存在");
        assertNotNull(sender2, "清除后应该重新创建");
        assertNotSame(sender1, sender2, "清除缓存后应该创建新实例");
    }

    /**
     * 测试：清除所有缓存
     */
    @Test
    void testEvictAllCache_shouldClearAllCachedInstances() {
        // given - 创建多个邮箱配置
        MailConfig config1 = createTestMailConfig(
            1L, "QQ邮箱", "smtp.qq.com", 587, "test1@qq.com", "password123", "notice"
        );
        MailConfig config2 = createTestMailConfig(
            2L, "Gmail", "smtp.gmail.com", 587, "test2@gmail.com", "password456", "finance"
        );
        
        JavaMailSender sender1 = factory.getMailSender(config1);
        JavaMailSender sender2 = factory.getMailSender(config2);

        // when - 清除所有缓存
        factory.evictAllCache();
        
        // 重新获取
        JavaMailSender newSender1 = factory.getMailSender(config1);
        JavaMailSender newSender2 = factory.getMailSender(config2);

        // then - 应该都是新实例
        assertNotSame(sender1, newSender1, "配置1应该重新创建");
        assertNotSame(sender2, newSender2, "配置2应该重新创建");
    }

    /**
     * 测试：SSL配置应该正确设置
     */
    @Test
    void testCreateMailSender_withSslEnabled() {
        // given - 启用SSL的配置
        MailConfig config = createTestMailConfig(
            1L, "Gmail", "smtp.gmail.com", 465, "test@gmail.com", "password123", "notice"
        );
        config.setSslEnabled(true);

        // when
        JavaMailSender mailSender = factory.createMailSender(config);

        // then
        assertNotNull(mailSender, "应该成功创建");
        JavaMailSenderImpl impl = (JavaMailSenderImpl) mailSender;
        
        // 验证SSL属性设置
        assertTrue(
            impl.getJavaMailProperties().getProperty("mail.smtp.ssl.enable").equals("true"),
            "SSL应该启用"
        );
    }

    /**
     * 测试：空配置应该抛出异常
     */
    @Test
    void testCreateMailSender_withNullConfig_shouldThrowException() {
        // when & then
        assertThrows(IllegalArgumentException.class,
            () -> factory.createMailSender(null),
            "空配置应该抛出IllegalArgumentException"
        );
    }

    /**
     * 测试：缺少必填字段应该抛出异常
     */
    @Test
    void testCreateMailSender_withMissingFields_shouldThrowException() {
        // given - host为空的配置
        MailConfig config = createTestMailConfig(
            1L, "测试", null, 587, "test@qq.com", "password123", "notice"
        );

        // when & then
        assertThrows(IllegalArgumentException.class,
            () -> factory.createMailSender(config),
            "缺少host应该抛出IllegalArgumentException"
        );
    }

    // ========== 辅助方法 ==========

    /**
     * 创建测试用的邮箱配置
     */
    private MailConfig createTestMailConfig(Long id, String name, String host, Integer port,
                                           String username, String password, String scenario) {
        MailConfig config = new MailConfig();
        config.setId(id);
        config.setName(name);
        config.setHost(host);
        config.setPort(port);
        config.setUsername(username);
        config.setPassword(password);
        config.setScenario(scenario);
        config.setProtocol("smtp");
        config.setEncoding("UTF-8");
        config.setSslEnabled(false);
        config.setAuthEnabled(true);
        config.setEnabled(true);
        return config;
    }
}
