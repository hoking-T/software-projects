package com.fitclub.module.payment;

import com.fitclub.module.payment.gateway.MockPaymentGateway;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MockPaymentGatewayTest {
    private final MockPaymentGateway gateway = new MockPaymentGateway();

    @Test
    void normalOrderSucceeds() {
        var res = gateway.mockPay("PAY001", new BigDecimal("299.00"), "MOCK_WECHAT");
        assertTrue(res.success());
        assertNotNull(res.tradeNo());
    }

    @Test
    void invalidAmountOrChannelReturnsFailure() {
        assertFalse(gateway.mockPay("PAY001", new BigDecimal("-1.00"), "MOCK_WECHAT").success());
        assertFalse(gateway.mockPay("PAY001", null, "MOCK_WECHAT").success());
        assertFalse(gateway.mockPay("PAY001", BigDecimal.ZERO, "UNKNOWN").success());
        assertTrue(gateway.mockPay("PAY001", BigDecimal.ZERO, "CASH").success());
    }
}
