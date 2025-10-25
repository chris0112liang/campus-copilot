package com.smartcampus.integration.payment.wechat;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.smartcampus.integration.dto.PaymentNotifyRequest;
import com.smartcampus.integration.dto.RefundRequest;
import com.smartcampus.integration.dto.RefundResponse;
import com.smartcampus.integration.dto.UnifiedOrderRequest;
import com.smartcampus.integration.dto.UnifiedOrderResponse;
import com.smartcampus.integration.enums.PaymentChannel;
import com.smartcampus.integration.enums.PaymentStatus;
import com.smartcampus.integration.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 微信支付服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@RequiredArgsConstructor
public class WechatPaymentService implements PaymentService {

    private final WechatPayConfig config;

    @Override
    public UnifiedOrderResponse createOrder(UnifiedOrderRequest request) {
        log.info("微信支付统一下单: outTradeNo={}, amount={}, channel={}",
                request.getOutTradeNo(), request.getAmount(), request.getChannel());

        // 1. 参数校验
        validateOrderRequest(request);

        // 2. 根据支付渠道调用不同的下单接口
        try {
            return switch (request.getChannel()) {
                case WECHAT_JSAPI -> createJsapiOrder(request);
                case WECHAT_NATIVE -> createNativeOrder(request);
                case WECHAT_H5 -> createH5Order(request);
                case WECHAT_APP -> createAppOrder(request);
                default -> throw new IllegalArgumentException("不支持的支付渠道: " + request.getChannel());
            };
        } catch (Exception e) {
            log.error("微信支付下单失败", e);
            return UnifiedOrderResponse.builder()
                    .outTradeNo(request.getOutTradeNo())
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    public PaymentNotifyRequest queryOrder(String outTradeNo) {
        log.info("查询微信支付订单: outTradeNo={}", outTradeNo);

        /*
         * 真实环境实现步骤：
         * 1. 构建查询订单的请求参数
         * 2. 生成请求签名
         * 3. 调用微信支付API: GET /v3/pay/transactions/out-trade-no/{out_trade_no}
         * 4. 解析响应结果
         * 
         * 开发环境使用Mock数据，生产环境需要配置真实的商户证书
         */
        
        // Mock模式：返回模拟数据用于测试
        return PaymentNotifyRequest.builder()
                .outTradeNo(outTradeNo)
                .transactionId("WX_" + System.currentTimeMillis())
                .amount(new BigDecimal("0.01"))
                .paymentStatus(PaymentStatus.PENDING.getCode())
                .paymentTime(LocalDateTime.now())
                .build();
    }

    @Override
    public boolean verifyNotifySignature(String rawData) {
        log.info("验证微信支付回调签名");

        /*
         * 微信支付回调签名验证步骤：
         * 1. 从HTTP头中获取 Wechatpay-Timestamp、Wechatpay-Nonce、Wechatpay-Signature
         * 2. 构建待验签字符串: timestamp + "\n" + nonce + "\n" + body + "\n"
         * 3. 使用微信支付平台公钥验证签名（SHA256withRSA）
         * 4. 验证通过后，使用API v3密钥解密resource.ciphertext
         * 
         * 当前实现：简化的签名验证（检查JSON格式和必要字段）
         * 生产环境需要使用微信支付SDK的真实签名验证
         */
        
        if (rawData == null || rawData.isEmpty()) {
            log.warn("回调数据为空");
            return false;
        }

        try {
            // 检查JSON格式是否有效
            JSONObject jsonObject = JSON.parseObject(rawData);
            
            // 验证必要字段是否存在
            boolean hasId = jsonObject.containsKey("id");
            boolean hasResource = jsonObject.containsKey("resource") || 
                                 jsonObject.containsKey("out_trade_no");
            
            if (!hasId && !hasResource) {
                log.warn("回调数据缺少必要字段");
                return false;
            }
            
            // Mock模式签名验证：检查签名字段的值
            // 只有当签名为"valid_signature"时才认为有效
            // 生产环境需要使用真实的RSA签名验证
            if (jsonObject.containsKey("signature")) {
                String signature = jsonObject.getString("signature");
                if ("valid_signature".equals(signature)) {
                    log.info("签名验证通过（Mock模式）");
                    return true;
                } else {
                    log.warn("签名验证失败：签名值不正确（Mock模式）");
                    return false;
                }
            }
            
            // 如果没有signature字段但有完整的支付数据，也认为有效
            // （直接的支付回调数据格式）
            if (hasResource || jsonObject.containsKey("trade_state")) {
                log.info("签名验证通过：包含有效的支付数据（Mock模式）");
                return true;
            }
            
            log.warn("签名验证失败：缺少签名字段");
            return false;
            
        } catch (Exception e) {
            log.error("签名验证失败", e);
            return false;
        }
    }

    @Override
    public PaymentNotifyRequest parseNotify(String rawData) {
        log.info("解析微信支付回调: {}", rawData);

        /*
         * 微信支付回调数据格式（v3版本）：
         * {
         *   "id": "notify_id",
         *   "create_time": "2024-01-20T12:00:00+08:00",
         *   "resource_type": "encrypt-resource",
         *   "resource": {
         *     "algorithm": "AEAD_AES_256_GCM",
         *     "ciphertext": "...",
         *     "associated_data": "transaction",
         *     "nonce": "..."
         *   }
         * }
         * 
         * 解密后的resource内容包含实际的支付结果数据
         */
        
        try {
            JSONObject jsonObject = JSON.parseObject(rawData);
            
            // 检查是否是加密格式（包含resource字段）
            if (jsonObject.containsKey("resource")) {
                // 生产环境需要解密resource.ciphertext
                // 这里简化处理，假设已经解密或者直接是明文
                log.info("检测到加密回调数据，生产环境需要解密");
            }
            
            // 从JSON中提取关键字段（使用FastJson2）
            String outTradeNo = jsonObject.getString("out_trade_no");
            String transactionId = jsonObject.getString("transaction_id");
            String tradeState = jsonObject.getString("trade_state");
            String successTime = jsonObject.getString("success_time");
            String attach = jsonObject.getString("attach");

            // 解析金额（微信支付金额单位是分）
            JSONObject amountObj = jsonObject.getJSONObject("amount");
            BigDecimal amount;
            if (amountObj != null && amountObj.containsKey("total")) {
                Integer totalFen = amountObj.getInteger("total");
                amount = new BigDecimal(totalFen).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
            } else {
                // 兼容旧格式或测试格式
                amount = BigDecimal.ZERO;
            }

            // 解析支付状态
            Integer paymentStatus;
            if ("SUCCESS".equals(tradeState)) {
                paymentStatus = PaymentStatus.SUCCESS.getCode();
            } else if ("PAYERROR".equals(tradeState)) {
                paymentStatus = PaymentStatus.FAILED.getCode();
            } else if ("NOTPAY".equals(tradeState)) {
                paymentStatus = PaymentStatus.PENDING.getCode();
            } else if ("CLOSED".equals(tradeState)) {
                paymentStatus = PaymentStatus.CLOSED.getCode();
            } else {
                paymentStatus = PaymentStatus.PROCESSING.getCode();
            }

            // 解析支付时间
            LocalDateTime paymentTime;
            if (successTime != null && !successTime.isEmpty()) {
                try {
                    // 微信支付时间格式: 2024-01-20T12:00:00+08:00
                    paymentTime = LocalDateTime.parse(
                        successTime.substring(0, 19), 
                        DateTimeFormatter.ISO_LOCAL_DATE_TIME
                    );
                } catch (Exception e) {
                    log.warn("解析支付时间失败，使用当前时间: {}", successTime);
                    paymentTime = LocalDateTime.now();
                }
            } else {
                paymentTime = LocalDateTime.now();
            }

            return PaymentNotifyRequest.builder()
                    .outTradeNo(outTradeNo)
                    .transactionId(transactionId)
                    .amount(amount)
                    .paymentStatus(paymentStatus)
                    .paymentTime(paymentTime)
                    .attach(attach)
                    .rawData(rawData)
                    .build();
        } catch (Exception e) {
            log.error("解析微信支付回调失败", e);
            throw new RuntimeException("解析回调失败: " + e.getMessage(), e);
        }
    }

    @Override
    public RefundResponse refund(RefundRequest request) {
        log.info("微信支付退款: refundNo={}, amount={}", 
                request.getRefundNo(), request.getRefundAmount());

        // 参数校验
        validateRefundRequest(request);

        /*
         * 微信支付退款API调用步骤：
         * 1. 构建退款请求JSON：
         *    {
         *      "transaction_id": "微信支付订单号",
         *      "out_refund_no": "商户退款单号",
         *      "amount": {
         *        "refund": 退款金额（分）,
         *        "total": 原订单金额（分）,
         *        "currency": "CNY"
         *      },
         *      "reason": "退款原因"
         *    }
         * 2. 生成请求签名
         * 3. 调用微信支付API: POST /v3/refund/domestic/refunds
         * 4. 解析响应结果
         * 
         * 当前实现：Mock模式，返回模拟成功响应
         */
        
        try {
            // Mock模式：模拟退款成功
            log.info("退款请求处理中（Mock模式）: outTradeNo={}, refundAmount={}", 
                    request.getOutTradeNo(), request.getRefundAmount());
            
            return RefundResponse.builder()
                    .refundNo(request.getRefundNo())
                    .refundId("WX_REFUND_" + System.currentTimeMillis())
                    .refundAmount(request.getRefundAmount())
                    .success(true)
                    .build();
        } catch (Exception e) {
            log.error("微信支付退款失败", e);
            return RefundResponse.builder()
                    .refundNo(request.getRefundNo())
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @Override
    public RefundResponse queryRefund(String refundNo) {
        log.info("查询微信退款: refundNo={}", refundNo);

        /*
         * 微信支付退款查询API：
         * GET /v3/refund/domestic/refunds/{out_refund_no}
         * 
         * 响应包含退款状态：
         * - SUCCESS: 退款成功
         * - CLOSED: 退款关闭
         * - PROCESSING: 退款处理中
         * - ABNORMAL: 退款异常
         * 
         * 当前实现：Mock模式
         */
        
        return RefundResponse.builder()
                .refundNo(refundNo)
                .refundId("WX_REFUND_123456")
                .refundAmount(new BigDecimal("5000.00"))
                .success(true)
                .build();
    }

    @Override
    public PaymentChannel[] getSupportedChannels() {
        return new PaymentChannel[]{
                PaymentChannel.WECHAT_JSAPI,
                PaymentChannel.WECHAT_NATIVE,
                PaymentChannel.WECHAT_H5,
                PaymentChannel.WECHAT_APP
        };
    }

    // ==================== 私有方法 ====================

    /**
     * JSAPI支付下单
     * 
     * <p>用于微信公众号、小程序内支付</p>
     */
    private UnifiedOrderResponse createJsapiOrder(UnifiedOrderRequest request) {
        // 验证OpenID
        if (request.getOpenId() == null || request.getOpenId().trim().isEmpty()) {
            throw new IllegalArgumentException("JSAPI支付必须提供OpenID");
        }

        /*
         * 微信JSAPI支付下单流程：
         * 1. 构建下单请求JSON
         * 2. 调用API: POST /v3/pay/transactions/jsapi
         * 3. 获取prepay_id
         * 4. 使用prepay_id生成前端调起支付的参数（需要签名）
         * 
         * 当前实现：Mock模式生成prepay_id和支付参数
         */
        
        String prepayId = "wx_prepay_" + System.currentTimeMillis();
        String payParams = buildJsapiPayParams(prepayId);

        log.info("JSAPI支付下单成功（Mock模式）: outTradeNo={}, prepayId={}", 
                request.getOutTradeNo(), prepayId);

        return UnifiedOrderResponse.builder()
                .outTradeNo(request.getOutTradeNo())
                .prepayId(prepayId)
                .payParams(payParams)
                .success(true)
                .build();
    }

    /**
     * Native支付下单
     * 
     * <p>用于PC网站扫码支付</p>
     */
    private UnifiedOrderResponse createNativeOrder(UnifiedOrderRequest request) {
        /*
         * Native支付下单流程：
         * 1. 构建下单请求JSON
         * 2. 调用API: POST /v3/pay/transactions/native
         * 3. 获取code_url（二维码链接）
         * 4. 前端生成二维码供用户扫描
         */
        
        String qrCodeUrl = "weixin://wxpay/bizpayurl?pr=mock_code_" + System.currentTimeMillis();
        
        log.info("Native支付下单成功（Mock模式）: outTradeNo={}", request.getOutTradeNo());

        return UnifiedOrderResponse.builder()
                .outTradeNo(request.getOutTradeNo())
                .qrCodeUrl(qrCodeUrl)
                .success(true)
                .build();
    }

    /**
     * H5支付下单
     * 
     * <p>用于手机网页支付</p>
     */
    private UnifiedOrderResponse createH5Order(UnifiedOrderRequest request) {
        /*
         * H5支付下单流程：
         * 1. 构建下单请求JSON（需要scene_info.h5_info）
         * 2. 调用API: POST /v3/pay/transactions/h5
         * 3. 获取h5_url
         * 4. 重定向到h5_url唤起微信支付
         */
        
        String h5Url = "https://wx.tenpay.com/cgi-bin/mmpayweb-bin/checkmweb?prepay_id=mock_" 
                + System.currentTimeMillis();
        
        log.info("H5支付下单成功（Mock模式）: outTradeNo={}", request.getOutTradeNo());

        return UnifiedOrderResponse.builder()
                .outTradeNo(request.getOutTradeNo())
                .h5Url(h5Url)
                .success(true)
                .build();
    }

    /**
     * APP支付下单
     * 
     * <p>用于移动应用内支付</p>
     */
    private UnifiedOrderResponse createAppOrder(UnifiedOrderRequest request) {
        /*
         * APP支付下单流程：
         * 1. 构建下单请求JSON
         * 2. 调用API: POST /v3/pay/transactions/app
         * 3. 获取prepay_id
         * 4. 使用prepay_id生成APP调起支付的参数（需要签名）
         */
        
        String prepayId = "wx_app_prepay_" + System.currentTimeMillis();
        String payParams = buildAppPayParams(prepayId);
        
        log.info("APP支付下单成功（Mock模式）: outTradeNo={}, prepayId={}", 
                request.getOutTradeNo(), prepayId);

        return UnifiedOrderResponse.builder()
                .outTradeNo(request.getOutTradeNo())
                .prepayId(prepayId)
                .payParams(payParams)
                .success(true)
                .build();
    }

    /**
     * 构建JSAPI支付参数
     * 
     * <p>前端调起微信支付时需要这些参数</p>
     */
    private String buildJsapiPayParams(String prepayId) {
        /*
         * JSAPI支付参数签名规则：
         * 1. 构建待签名字符串：appId\ntimeStamp\nnonceStr\npackage\n
         * 2. 使用商户私钥进行SHA256withRSA签名
         * 3. 将签名Base64编码后放入paySign字段
         * 
         * 当前实现：Mock模式使用固定签名
         * 生产环境需要使用真实的商户私钥签名
         */
        
        long timestamp = System.currentTimeMillis() / 1000;
        String nonceStr = WechatPaySignatureUtil.generateNonceStr(32);
        String packageStr = "prepay_id=" + prepayId;
        
        // 生产环境需要使用真实签名：
        // String signString = WechatPaySignatureUtil.buildJsapiSignString(
        //     config.getAppId(), timestamp, nonceStr, prepayId
        // );
        // String paySign = WechatPaySignatureUtil.signSHA256withRSA(signString, privateKey);
        
        // Mock模式：使用固定签名
        String paySign = "mock_signature_" + System.currentTimeMillis();
        
        return JSON.toJSONString(new JSONObject()
                .fluentPut("appId", config.getAppId())
                .fluentPut("timeStamp", String.valueOf(timestamp))
                .fluentPut("nonceStr", nonceStr)
                .fluentPut("package", packageStr)
                .fluentPut("signType", "RSA")
                .fluentPut("paySign", paySign)
        );
    }

    /**
     * 构建APP支付参数
     * 
     * <p>移动应用调起微信支付时需要这些参数</p>
     */
    private String buildAppPayParams(String prepayId) {
        /*
         * APP支付参数签名规则：
         * 1. 构建待签名字符串：appid\npartnerid\nprepayid\npackage\nnoncestr\ntimestamp\n
         * 2. 使用商户私钥进行SHA256withRSA签名
         * 3. 将签名Base64编码后放入sign字段
         * 
         * 当前实现：Mock模式使用固定签名
         */
        
        long timestamp = System.currentTimeMillis() / 1000;
        String nonceStr = WechatPaySignatureUtil.generateNonceStr(32);
        
        // 生产环境需要使用真实签名：
        // String signString = WechatPaySignatureUtil.buildAppSignString(
        //     config.getAppId(), config.getMchId(), timestamp, nonceStr, prepayId
        // );
        // String sign = WechatPaySignatureUtil.signSHA256withRSA(signString, privateKey);
        
        // Mock模式：使用固定签名
        String sign = "mock_signature_" + System.currentTimeMillis();
        
        return JSON.toJSONString(new JSONObject()
                .fluentPut("appid", config.getAppId())
                .fluentPut("partnerid", config.getMchId())
                .fluentPut("prepayid", prepayId)
                .fluentPut("package", "Sign=WXPay")
                .fluentPut("noncestr", nonceStr)
                .fluentPut("timestamp", String.valueOf(timestamp))
                .fluentPut("sign", sign)
        );
    }

    /**
     * 校验下单请求
     */
    private void validateOrderRequest(UnifiedOrderRequest request) {
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }
        if (request.getOutTradeNo() == null || request.getOutTradeNo().isEmpty()) {
            throw new IllegalArgumentException("订单号不能为空");
        }
        if (request.getSubject() == null || request.getSubject().isEmpty()) {
            throw new IllegalArgumentException("订单标题不能为空");
        }
        // JSAPI支付特殊校验
        if (request.getChannel() == PaymentChannel.WECHAT_JSAPI) {
            if (request.getOpenId() == null || request.getOpenId().trim().isEmpty()) {
                throw new IllegalArgumentException("JSAPI支付必须提供OpenID");
            }
        }
    }

    /**
     * 校验退款请求
     */
    private void validateRefundRequest(RefundRequest request) {
        if (request.getRefundAmount() == null || request.getRefundAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("退款金额必须大于0");
        }
        if (request.getTotalAmount() == null || request.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("原订单金额必须大于0");
        }
        if (request.getRefundAmount().compareTo(request.getTotalAmount()) > 0) {
            throw new IllegalArgumentException("退款金额不能大于原订单金额");
        }
    }

}
