package com.fitclub.module.payment.vo;

import com.fitclub.module.payment.entity.PaymentFlow;
import com.fitclub.module.payment.entity.PaymentOrder;

public record PaymentResult(String orderNo, String payStatus, String tradeNo, Long cardId) {
    public static PaymentResult of(PaymentOrder order) {
        return new PaymentResult(order.getOrderNo(), order.getPayStatus(), null, null);
    }
    public static PaymentResult success(PaymentOrder order, PaymentFlow flow, Long cardId) {
        return new PaymentResult(order.getOrderNo(), "PAID", flow.getTradeNo(), cardId);
    }
}
