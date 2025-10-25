package com.smartcampus.common.infrastructure.serializer;
import com.smartcampus.common.test.BaseUnitTest;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 敏感数据脱敏序列化器测试
 *
 * @author BaSui
 * @date 2025-10-16
 */
@DisplayName("敏感数据脱敏序列化器测试")
class MaskSerializerTest extends BaseUnitTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        super.setUp();
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("手机号脱敏序列化测试")
    void testPhoneMaskSerializer() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setPhone("13800138000");
        user.setName("张三");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("138****8000"), "手机号应该被脱敏为 138****8000");
        assertFalse(json.contains("13800138000"), "不应该包含原始手机号");
        assertTrue(json.contains("张三"), "姓名不应该被脱敏");
    }

    @Test
    @DisplayName("身份证号脱敏序列化测试")
    void testIdCardMaskSerializer() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setIdCard("110101199001011234");
        user.setName("李四");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("110***********1234"), "身份证应该被脱敏为 110***********1234");
        assertFalse(json.contains("110101199001011234"), "不应该包含原始身份证号");
    }

    @Test
    @DisplayName("邮箱脱敏序列化测试")
    void testEmailMaskSerializer() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setEmail("zhangsan@example.com");
        user.setName("王五");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("zha***@example.com"), "邮箱应该被脱敏");
        assertFalse(json.contains("zhangsan@example.com"), "不应该包含原始邮箱");
    }

    @Test
    @DisplayName("姓名脱敏序列化测试")
    void testNameMaskSerializer() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setRealName("张三丰");
        user.setName("测试");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("张*丰"), "姓名应该被脱敏为 张*丰");
        assertFalse(json.contains("张三丰"), "不应该包含原始姓名");
    }

    @Test
    @DisplayName("银行卡号脱敏序列化测试")
    void testBankCardMaskSerializer() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setBankCard("6222600012341234");
        user.setName("测试");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("6222 **** **** 1234"), "银行卡应该被脱敏");
        assertFalse(json.contains("6222600012341234"), "不应该包含原始银行卡号");
    }

    @Test
    @DisplayName("null值处理测试")
    void testNullValueHandling() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setPhone(null);
        user.setIdCard(null);
        user.setEmail(null);
        user.setName("测试");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("\"phone\":null"), "null手机号应该序列化为null");
        assertTrue(json.contains("\"idCard\":null"), "null身份证应该序列化为null");
        assertTrue(json.contains("\"email\":null"), "null邮箱应该序列化为null");
    }

    @Test
    @DisplayName("空字符串处理测试")
    void testEmptyStringHandling() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setPhone("");
        user.setIdCard("");
        user.setEmail("");
        user.setName("测试");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then
        assertTrue(json.contains("\"phone\":\"\""), "空手机号应该序列化为空字符串");
    }

    @Test
    @DisplayName("异常数据处理测试 - 手机号长度不足")
    void testInvalidPhoneLength() throws JsonProcessingException {
        // Given
        TestUser user = new TestUser();
        user.setPhone("123"); // 长度不足11位
        user.setName("测试");

        // When
        String json = objectMapper.writeValueAsString(user);

        // Then - 长度不足的手机号应原样返回
        assertTrue(json.contains("\"phone\":\"123\""), "长度不足的手机号应原样返回");
    }

    /**
     * 测试用户实体（使用脱敏序列化器）
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class TestUser {
        private String name;

        @JsonSerialize(using = PhoneMaskSerializer.class)
        private String phone;

        @JsonSerialize(using = IdCardMaskSerializer.class)
        private String idCard;

        @JsonSerialize(using = EmailMaskSerializer.class)
        private String email;

        @JsonSerialize(using = NameMaskSerializer.class)
        private String realName;

        @JsonSerialize(using = BankCardMaskSerializer.class)
        private String bankCard;
    }
}
