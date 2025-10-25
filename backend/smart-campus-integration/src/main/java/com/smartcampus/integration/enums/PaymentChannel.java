package com.smartcampus.integration.enums;

import lombok.Getter;

/**
 * 支付渠道枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum PaymentChannel {
    WECHAT_JSAPI(1, "微信JSAPI", "JSAPI支付，适用于公众号/小程序"),
    WECHAT_H5(2, "微信H5", "H5支付，适用于手机浏览器"),
    WECHAT_NATIVE(3, "微信扫码", "Native支付，生成二维码"),
    WECHAT_APP(4, "微信APP", "APP支付"),

    ALIPAY_PAGE(11, "支付宝网页", "电脑网站支付"),
    ALIPAY_WAP(12, "支付宝手机", "手机网站支付"),
    ALIPAY_QR(13, "支付宝扫码", "当面付扫码"),
    ALIPAY_APP(14, "支付宝APP", "APP支付"),

    UNIONPAY_WEB(21, "银联网页", "网页支付"),
    UNIONPAY_QR(22, "银联扫码", "二维码支付"),

    OFFLINE_CASH(91, "线下现金", "现金缴费"),
    OFFLINE_POS(92, "线下POS", "POS机刷卡");

    private final Integer code;
    private final String name;
    private final String description;

    PaymentChannel(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static PaymentChannel fromCode(Integer code) {
        for (PaymentChannel channel : values()) {
            if (channel.code.equals(code)) {
                return channel;
            }
        }
        throw new IllegalArgumentException("Invalid payment channel code: " + code);
    }

    public boolean isWechat() {
        return code >= 1 && code <= 10;
    }

    public boolean isAlipay() {
        return code >= 11 && code <= 20;
    }

    public boolean isUnionPay() {
        return code >= 21 && code <= 30;
    }

    public boolean isOffline() {
        return code >= 91;
    }
}
