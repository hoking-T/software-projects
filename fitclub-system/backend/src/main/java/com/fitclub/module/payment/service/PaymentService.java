package com.fitclub.module.payment.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.payment.dto.PaymentOrderCreateDTO;
import com.fitclub.module.payment.entity.PaymentFlow;
import com.fitclub.module.payment.entity.PaymentOrder;
import com.fitclub.module.payment.vo.PaymentResult;

public interface PaymentService {
    PaymentOrder createOrder(PaymentOrderCreateDTO dto, Long createBy);
    PaymentResult pay(String orderNo, String idempotencyKey, String channel);
    IPage<PaymentFlow> flows(long page, long size, String orderNo, String channel);
}
