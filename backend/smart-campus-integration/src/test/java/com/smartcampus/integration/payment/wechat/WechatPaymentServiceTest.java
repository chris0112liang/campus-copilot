package com.smartcampus.integration.payment.wechat;
import com.smartcampus.integration.BaseTest;

import com.smartcampus.integration.dto.*;
import com.smartcampus.integration.enums.PaymentChannel;
import com.smartcampus.integration.enums.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 微信支付服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("微信支付服务测试")
class WechatPaymentServiceTest extends BaseTest {

    private WechatPaymentService wechatPaymentService;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 配置微信支付
        WechatPayConfig config = WechatPayConfig.builder()
                .appId("wx1234567890")
                .mchId("1234567890")
                .apiV3Key("test-api-v3-key-32-characters!")
                .privateKeyPath("classpath:wechat/apiclient_key.pem")
                .serialNo("TEST_SERIAL_NO")
                .notifyUrl("https://example.com/notify")
                .build();

        wechatPaymentService = new WechatPaymentService(config);
    }

    @Test
    @DisplayName("测试1：JSAPI支付 - 统一下单成功")
    void testCreateOrder_JSAPI_Success() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .body("2024年秋季学期学费")
                .amount(new BigDecimal("5000.00"))
                .channel(PaymentChannel.WECHAT_JSAPI)
                .userId(10001L)
                .openId("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
                .clientIp("192.168.1.100")
                .notifyUrl("https://example.com/notify/wechat")
                .expireTime(LocalDateTime.now().plusMinutes(30))
                .attach("{\"studentId\":10001,\"feeId\":20001}")
                .build();

        // Act
        UnifiedOrderResponse response = wechatPaymentService.createOrder(request);

        // Assert
        assertNotNull(response, "响应不能为空");
        assertTrue(response.getSuccess(), "下单应该成功");
        assertNotNull(response.getPrepayId(), "应该返回prepayId");
        assertNotNull(response.getPayParams(), "应该返回支付参数");
        assertEquals(request.getOutTradeNo(), response.getOutTradeNo(), "订单号应该一致");
    }

    @Test
    @DisplayName("测试2：Native支付 - 生成支付二维码")
    void testCreateOrder_Native_GenerateQRCode() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .body("2024年秋季学期学费")
                .amount(new BigDecimal("5000.00"))
                .channel(PaymentChannel.WECHAT_NATIVE)
                .userId(10001L)
                .clientIp("192.168.1.100")
                .notifyUrl("https://example.com/notify/wechat")
                .build();

        // Act
        UnifiedOrderResponse response = wechatPaymentService.createOrder(request);

        // Assert
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertNotNull(response.getQrCodeUrl(), "Native支付应该返回二维码URL");
        assertTrue(response.getQrCodeUrl().startsWith("weixin://"), 
                   "二维码URL应该是微信协议");
    }

    @Test
    @DisplayName("测试3：H5支付 - 生成跳转URL")
    void testCreateOrder_H5_GenerateUrl() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .body("2024年秋季学期学费")
                .amount(new BigDecimal("5000.00"))
                .channel(PaymentChannel.WECHAT_H5)
                .userId(10001L)
                .clientIp("192.168.1.100")
                .notifyUrl("https://example.com/notify/wechat")
                .build();

        // Act
        UnifiedOrderResponse response = wechatPaymentService.createOrder(request);

        // Assert
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertNotNull(response.getH5Url(), "H5支付应该返回跳转URL");
    }

    @Test
    @DisplayName("测试4：查询订单 - 订单存在")
    void testQueryOrder_OrderExists() {
        // Arrange
        String outTradeNo = "TEST_ORDER_" + System.currentTimeMillis();

        // 先创建订单
        UnifiedOrderRequest createRequest = UnifiedOrderRequest.builder()
                .outTradeNo(outTradeNo)
                .subject("学费缴纳")
                .body("测试订单")
                .amount(new BigDecimal("0.01"))
                .channel(PaymentChannel.WECHAT_NATIVE)
                .userId(10001L)
                .clientIp("192.168.1.100")
                .build();
        wechatPaymentService.createOrder(createRequest);

        // Act
        PaymentNotifyRequest queryResult = wechatPaymentService.queryOrder(outTradeNo);

        // Assert
        assertNotNull(queryResult);
        assertEquals(outTradeNo, queryResult.getOutTradeNo());
        assertNotNull(queryResult.getPaymentStatus());
    }

    @Test
    @DisplayName("测试5：验证支付回调签名 - 签名正确")
    void testVerifyNotifySignature_Valid() {
        // Arrange
        String validNotifyData = buildMockNotifyData(true);

        // Act
        boolean isValid = wechatPaymentService.verifyNotifySignature(validNotifyData);

        // Assert
        assertTrue(isValid, "有效签名应该验证通过");
    }

    @Test
    @DisplayName("测试6：验证支付回调签名 - 签名错误")
    void testVerifyNotifySignature_Invalid() {
        // Arrange
        String invalidNotifyData = buildMockNotifyData(false);

        // Act
        boolean isValid = wechatPaymentService.verifyNotifySignature(invalidNotifyData);

        // Assert
        assertFalse(isValid, "无效签名应该验证失败");
    }

    @Test
    @DisplayName("测试7：解析支付回调 - 支付成功")
    void testParseNotify_PaymentSuccess() {
        // Arrange
        String notifyData = buildMockSuccessNotifyData();

        // Act
        PaymentNotifyRequest notify = wechatPaymentService.parseNotify(notifyData);

        // Assert
        assertNotNull(notify);
        assertEquals("TEST_ORDER_123456", notify.getOutTradeNo());
        assertEquals("WX_TRANS_123456", notify.getTransactionId());
        assertEquals(new BigDecimal("5000.00"), notify.getAmount());
        assertEquals(PaymentStatus.SUCCESS.getCode(), notify.getPaymentStatus());
        assertNotNull(notify.getPaymentTime());
    }

    @Test
    @DisplayName("测试8：退款 - 全额退款成功")
    void testRefund_FullRefund_Success() {
        // Arrange
        RefundRequest refundRequest = RefundRequest.builder()
                .outTradeNo("TEST_ORDER_123456")
                .transactionId("WX_TRANS_123456")
                .refundNo("REFUND_" + System.currentTimeMillis())
                .totalAmount(new BigDecimal("5000.00"))
                .refundAmount(new BigDecimal("5000.00"))
                .reason("学生退学，退还学费")
                .notifyUrl("https://example.com/notify/refund")
                .build();

        // Act
        RefundResponse response = wechatPaymentService.refund(refundRequest);

        // Assert
        assertNotNull(response);
        assertTrue(response.getSuccess(), "退款应该成功");
        assertEquals(refundRequest.getRefundNo(), response.getRefundNo());
        assertEquals(refundRequest.getRefundAmount(), response.getRefundAmount());
        assertNotNull(response.getRefundId(), "应该返回微信退款单号");
    }

    @Test
    @DisplayName("测试9：退款 - 部分退款成功")
    void testRefund_PartialRefund_Success() {
        // Arrange
        RefundRequest refundRequest = RefundRequest.builder()
                .outTradeNo("TEST_ORDER_123456")
                .transactionId("WX_TRANS_123456")
                .refundNo("REFUND_" + System.currentTimeMillis())
                .totalAmount(new BigDecimal("5000.00"))
                .refundAmount(new BigDecimal("1000.00")) // 部分退款
                .reason("退部分课程费用")
                .build();

        // Act
        RefundResponse response = wechatPaymentService.refund(refundRequest);

        // Assert
        assertNotNull(response);
        assertTrue(response.getSuccess());
        assertEquals(new BigDecimal("1000.00"), response.getRefundAmount());
    }

    @Test
    @DisplayName("测试10：查询退款 - 退款成功")
    void testQueryRefund_Success() {
        // Arrange
        String refundNo = "REFUND_123456";

        // Act
        RefundResponse response = wechatPaymentService.queryRefund(refundNo);

        // Assert
        assertNotNull(response);
        assertEquals(refundNo, response.getRefundNo());
        assertTrue(response.getSuccess());
    }

    @Test
    @DisplayName("测试11：订单金额校验 - 金额为0")
    void testCreateOrder_InvalidAmount_Zero() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .amount(BigDecimal.ZERO) // 金额为0
                .channel(PaymentChannel.WECHAT_JSAPI)
                .openId("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
                     () -> wechatPaymentService.createOrder(request),
                     "金额为0应该抛出异常");
    }

    @Test
    @DisplayName("测试12：订单金额校验 - 金额为负数")
    void testCreateOrder_InvalidAmount_Negative() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .amount(new BigDecimal("-100.00")) // 负数
                .channel(PaymentChannel.WECHAT_JSAPI)
                .openId("oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                     () -> wechatPaymentService.createOrder(request));
    }

    @Test
    @DisplayName("测试13：JSAPI支付 - 缺少OpenID")
    void testCreateOrder_JSAPI_MissingOpenId() {
        // Arrange
        UnifiedOrderRequest request = UnifiedOrderRequest.builder()
                .outTradeNo("TEST_ORDER_" + System.currentTimeMillis())
                .subject("学费缴纳")
                .amount(new BigDecimal("5000.00"))
                .channel(PaymentChannel.WECHAT_JSAPI)
                // 缺少openId
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                     () -> wechatPaymentService.createOrder(request),
                     "JSAPI支付缺少OpenID应该抛出异常");
    }

    @Test
    @DisplayName("测试14：获取支持的支付渠道")
    void testGetSupportedChannels() {
        // Act
        PaymentChannel[] channels = wechatPaymentService.getSupportedChannels();

        // Assert
        assertNotNull(channels);
        assertTrue(channels.length >= 4, "至少支持4种微信支付方式");
        assertTrue(containsChannel(channels, PaymentChannel.WECHAT_JSAPI));
        assertTrue(containsChannel(channels, PaymentChannel.WECHAT_NATIVE));
        assertTrue(containsChannel(channels, PaymentChannel.WECHAT_H5));
        assertTrue(containsChannel(channels, PaymentChannel.WECHAT_APP));
    }

    // ==================== 辅助方法 ====================

    private String buildMockNotifyData(boolean valid) {
        // Mock微信支付回调数据（简化版）
        if (valid) {
            return "{\"id\":\"notify_id\",\"create_time\":\"2024-01-17T12:00:00+08:00\",\"resource\":{\"ciphertext\":\"encrypted_data\"},\"signature\":\"valid_signature\"}";
        } else {
            return "{\"id\":\"notify_id\",\"signature\":\"invalid_signature\"}";
        }
    }

    private String buildMockSuccessNotifyData() {
        return "{"
                + "\"out_trade_no\":\"TEST_ORDER_123456\","
                + "\"transaction_id\":\"WX_TRANS_123456\","
                + "\"trade_state\":\"SUCCESS\","
                + "\"amount\":{\"total\":500000,\"currency\":\"CNY\"},"
                + "\"success_time\":\"2024-01-17T12:00:00+08:00\","
                + "\"attach\":\"{\\\"feeId\\\":20001}\""
                + "}";
    }

    private boolean containsChannel(PaymentChannel[] channels, PaymentChannel target) {
        for (PaymentChannel channel : channels) {
            if (channel == target) {
                return true;
            }
        }
        return false;
    }
}
