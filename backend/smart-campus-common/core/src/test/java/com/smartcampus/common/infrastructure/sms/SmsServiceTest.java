package com.smartcampus.common.infrastructure.sms;
import com.smartcampus.common.test.BaseUnitTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 短信服务测试
 *
 * @author BaSui
 * @date 2025-10-20
 */
@DisplayName("短信服务测试")
class SmsServiceTest extends BaseUnitTest {

    private SmsService smsService;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // 使用Mock配置
        SmsConfig config = SmsConfig.builder()
                .provider(SmsProvider.ALIYUN)
                .accessKeyId("test_access_key")
                .accessKeySecret("test_access_secret")
                .signName("智慧校园")
                .templateCode("SMS_TEST_001")
                .mockMode(true) // 开启Mock模式用于测试
                .build();

        smsService = new AliyunSmsService(config);
    }

    @Test
    @DisplayName("测试1：发送验证码短信 - 成功")
    void testSendVerificationCode_Success() {
        // Arrange
        String phone = "13800138000";
        String code = "123456";

        // Act
        SmsResult result = smsService.sendVerificationCode(phone, code);

        // Assert
        assertNotNull(result, "结果不能为空");
        assertTrue(result.isSuccess(), "发送应该成功");
        assertNull(result.getErrorMessage(), "成功时错误信息应为空");
        assertNotNull(result.getBizId(), "应该返回业务ID");
        assertEquals(phone, result.getPhone(), "手机号应该一致");
    }

    @Test
    @DisplayName("测试2：发送验证码短信 - 手机号格式错误")
    void testSendVerificationCode_InvalidPhone() {
        // Arrange
        String invalidPhone = "1234567"; // 无效手机号
        String code = "123456";

        // Act
        SmsResult result = smsService.sendVerificationCode(invalidPhone, code);

        // Assert
        assertNotNull(result);
        assertFalse(result.isSuccess(), "无效手机号应该失败");
        assertNotNull(result.getErrorMessage(), "应该有错误信息");
        assertTrue(result.getErrorMessage().contains("手机号"), "错误信息应该提示手机号问题");
    }

    @Test
    @DisplayName("测试3：发送验证码短信 - 验证码为空")
    void testSendVerificationCode_EmptyCode() {
        // Arrange
        String phone = "13800138000";
        String emptyCode = "";

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> smsService.sendVerificationCode(phone, emptyCode),
                "验证码为空应该抛出异常");
    }

    @Test
    @DisplayName("测试4：发送模板短信 - 成功")
    void testSendTemplateSms_Success() {
        // Arrange
        String phone = "13800138000";
        String templateCode = "SMS_TEST_001";
        SmsTemplate template = SmsTemplate.builder()
                .phone(phone)
                .templateCode(templateCode)
                .param("code", "123456")
                .param("product", "智慧校园")
                .build();

        // Act
        SmsResult result = smsService.send(template);

        // Assert
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(phone, result.getPhone());
    }

    @Test
    @DisplayName("测试5：批量发送短信 - 成功")
    void testBatchSend_Success() {
        // Arrange
        String[] phones = {"13800138000", "13800138001", "13800138002"};
        String templateCode = "SMS_TEST_001";
        SmsTemplate template = SmsTemplate.builder()
                .templateCode(templateCode)
                .param("content", "系统通知")
                .build();

        // Act
        SmsResult[] results = smsService.batchSend(phones, template);

        // Assert
        assertNotNull(results);
        assertEquals(3, results.length, "应该返回3个结果");
        for (int i = 0; i < results.length; i++) {
            assertTrue(results[i].isSuccess(), "第" + (i + 1) + "条应该成功");
            assertEquals(phones[i], results[i].getPhone());
        }
    }

    @Test
    @DisplayName("测试6：批量发送短信 - 部分失败")
    void testBatchSend_PartialFailure() {
        // Arrange
        String[] phones = {"13800138000", "invalid", "13800138002"};
        SmsTemplate template = SmsTemplate.builder()
                .templateCode("SMS_TEST_001")
                .param("content", "测试")
                .build();

        // Act
        SmsResult[] results = smsService.batchSend(phones, template);

        // Assert
        assertNotNull(results);
        assertEquals(3, results.length);
        assertTrue(results[0].isSuccess(), "第1条应该成功");
        assertFalse(results[1].isSuccess(), "第2条应该失败（无效手机号）");
        assertTrue(results[2].isSuccess(), "第3条应该成功");
    }

    @Test
    @DisplayName("测试7：手机号验证 - 正确格式")
    void testValidatePhone_ValidFormats() {
        assertTrue(smsService.validatePhone("13800138000"));
        assertTrue(smsService.validatePhone("15912345678"));
        assertTrue(smsService.validatePhone("18812345678"));
    }

    @Test
    @DisplayName("测试8：手机号验证 - 错误格式")
    void testValidatePhone_InvalidFormats() {
        assertFalse(smsService.validatePhone("1380013800")); // 长度不对
        assertFalse(smsService.validatePhone("12345678901")); // 不是1开头
        assertFalse(smsService.validatePhone("138001380ab")); // 包含字母
        assertFalse(smsService.validatePhone("")); // 空字符串
        assertFalse(smsService.validatePhone(null)); // null
    }

    @Test
    @DisplayName("测试9：查询发送状态 - 成功")
    void testQueryStatus_Success() {
        // Arrange
        String phone = "13800138000";
        String bizId = "MOCK_BIZ_ID_123";

        // Act
        SmsStatusResult status = smsService.queryStatus(phone, bizId);

        // Assert
        assertNotNull(status);
        assertTrue(status.isSuccess());
        assertEquals(phone, status.getPhone());
        assertEquals(bizId, status.getBizId());
        assertNotNull(status.getSendStatus());
    }

    @Test
    @DisplayName("测试10：配置验证 - AccessKeyId为空")
    void testConfig_EmptyAccessKeyId() {
        // Arrange
        SmsConfig invalidConfig = SmsConfig.builder()
                .provider(SmsProvider.ALIYUN)
                .accessKeyId("") // 空的
                .accessKeySecret("secret")
                .signName("测试")
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> new AliyunSmsService(invalidConfig),
                "AccessKeyId为空应该抛出异常");
    }

    @Test
    @DisplayName("测试11：发送密码重置短信 - 成功")
    void testSendPasswordResetSms_Success() {
        // Arrange
        String phone = "13800138000";
        String code = "888888";

        // Act
        SmsResult result = smsService.sendPasswordResetCode(phone, code);

        // Assert
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(phone, result.getPhone());
    }

    @Test
    @DisplayName("测试12：发送登录提醒短信 - 成功")
    void testSendLoginNotification_Success() {
        // Arrange
        String phone = "13800138000";
        String location = "北京市";
        String ipAddress = "192.168.1.1";

        // Act
        SmsResult result = smsService.sendLoginNotification(phone, location, ipAddress);

        // Assert
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(phone, result.getPhone());
    }

    @Test
    @DisplayName("测试13：获取支持的短信类型")
    void testGetSupportedTypes() {
        // Act
        SmsType[] types = smsService.getSupportedTypes();

        // Assert
        assertNotNull(types);
        assertTrue(types.length >= 3, "至少支持3种短信类型");
    }

    @Test
    @DisplayName("测试14：腾讯云SMS服务 - 验证码发送")
    void testTencentCloudSms_SendVerificationCode() {
        // Arrange
        SmsConfig config = SmsConfig.builder()
                .provider(SmsProvider.TENCENT)
                .accessKeyId("test_secret_id")
                .accessKeySecret("test_secret_key")
                .signName("智慧校园")
                .appId("test_app_id")
                .mockMode(true)
                .build();
        
        SmsService tencentSms = new TencentSmsService(config);
        String phone = "13800138000";
        String code = "654321";

        // Act
        SmsResult result = tencentSms.sendVerificationCode(phone, code);

        // Assert
        assertNotNull(result);
        assertTrue(result.isSuccess(), "腾讯云发送应该成功");
        assertEquals(phone, result.getPhone());
    }
}
