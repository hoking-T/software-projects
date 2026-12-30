package com.fitclub.module.payment.gateway;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 内置模拟支付网关 Stub：不产生真实资金流 */
@Component
public class MockPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResult mockPay(String orderNo, BigDecimal amount, String channel) {
        if (amount == null || amount.signum() < 0) {
            return GatewayResult.fail("金额非法");
        }
        if (!"MOCK_WECHAT".equals(channel) && !"MOCK_ALIPAY".equals(channel) && !"CASH".equals(channel)) {
            return GatewayResult.fail("不支持的支付渠道");
        }
        String tradeNo = "TRD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", Math.abs(orderNo.hashCode() % 10000));
        return GatewayResult.ok(tradeNo);
    }
}
