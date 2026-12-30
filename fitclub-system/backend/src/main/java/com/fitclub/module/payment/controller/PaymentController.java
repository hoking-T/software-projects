package com.fitclub.module.payment.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.Result;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.payment.dto.PaymentOrderCreateDTO;
import com.fitclub.module.payment.entity.PaymentFlow;
import com.fitclub.module.payment.entity.PaymentOrder;
import com.fitclub.module.payment.service.PaymentService;
import com.fitclub.module.payment.vo.PaymentResult;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import com.fitclub.security.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @OperationLog(module = "缴费支付", operation = "创建缴费订单")
    @PostMapping("/orders")
    public Result<PaymentOrder> createOrder(@Valid @RequestBody PaymentOrderCreateDTO dto) {
        Long createBy = UserContext.get() == null ? null : UserContext.get().userId();
        return Result.ok(paymentService.createOrder(dto, createBy));
    }

    /** IF-02：模拟支付，Header 携带 Idempotency-Key；重复请求返回原回执 */
    @OperationLog(module = "缴费支付", operation = "模拟支付")
    @PostMapping("/{orderNo}/pay")
    public Result<PaymentResult> pay(@PathVariable String orderNo,
                                     @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                                     @RequestParam(defaultValue = "MOCK_WECHAT") String channel) {
        return Result.ok(paymentService.pay(orderNo, idempotencyKey, channel));
    }

    @DataScope(type = DataScope.Type.ADMIN_ALL)
    @GetMapping("/flows")
    public Result<IPage<PaymentFlow>> flows(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "20") long size,
                                           @RequestParam(required = false) String orderNo,
                                           @RequestParam(required = false) String channel) {
        return Result.ok(paymentService.flows(page, size, orderNo, channel));
    }
}
