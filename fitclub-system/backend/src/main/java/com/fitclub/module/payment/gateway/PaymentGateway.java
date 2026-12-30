package com.fitclub.module.payment.gateway;

import java.math.BigDecimal;

/** 支付网关适配接口，后续可无缝替换为微信/支付宝沙箱 */
public interface PaymentGateway {
    GatewayResult mockPay(String orderNo, BigDecimal amount, String channel);

    record GatewayResult(boolean success, String tradeNo, String message) {
        public static GatewayResult ok(String tradeNo) { return new GatewayResult(true, tradeNo, "OK"); }
        public static GatewayResult fail(String message) { return new GatewayResult(false, null, message); }
    }
}
