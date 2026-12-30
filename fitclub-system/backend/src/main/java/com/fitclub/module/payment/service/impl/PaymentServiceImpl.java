package com.fitclub.module.payment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.mapper.MemberCardTypeMapper;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.payment.dto.PaymentOrderCreateDTO;
import com.fitclub.module.payment.entity.PaymentFlow;
import com.fitclub.module.payment.entity.PaymentOrder;
import com.fitclub.module.payment.gateway.PaymentGateway;
import com.fitclub.module.payment.mapper.PaymentFlowMapper;
import com.fitclub.module.payment.mapper.PaymentOrderMapper;
import com.fitclub.module.payment.service.PaymentService;
import com.fitclub.module.payment.vo.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 对应《系统实现及部署报告》代码 4-5：CAS + 幂等 + 同一本地事务开卡 */
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentOrderMapper orderMapper;
    private final PaymentFlowMapper flowMapper;
    private final MemberCardTypeMapper typeMapper;
    private final CardService cardService;
    private final PaymentGateway paymentGateway;
    private final PlatformTransactionManager txManager;

    @Override
    public PaymentOrder createOrder(PaymentOrderCreateDTO dto, Long createBy) {
        MemberCardType type = typeMapper.selectById(dto.getCardTypeId());
        if (type == null || !Integer.valueOf(1).equals(type.getStatus())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "卡类型不存在或已停用");
        }
        if (dto.getIdempotencyKey() != null) {
            PaymentOrder existing = orderMapper.selectOne(Wrappers.<PaymentOrder>lambdaQuery()
                    .eq(PaymentOrder::getIdempotencyKey, dto.getIdempotencyKey()));
            if (existing != null) return existing;
        }
        PaymentOrder order = new PaymentOrder();
        order.setOrderNo(nextOrderNo());
        order.setMemberId(dto.getMemberId());
        order.setCardTypeId(dto.getCardTypeId());
        order.setAmount(type.getPrice());
        order.setPayStatus("UNPAID");
        order.setIdempotencyKey(dto.getIdempotencyKey());
        order.setCreateBy(createBy);
        orderMapper.insert(order);
        return order;
    }

    @Override
    public PaymentResult pay(String orderNo, String idempotencyKey, String channel) {
        String payChannel = channel == null ? "MOCK_WECHAT" : channel;
        PaymentOrder order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        if ("PAID".equals(order.getPayStatus())) return PaymentResult.of(order);
        if (!"UNPAID".equals(order.getPayStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        // CAS 抢占：UNPAID -> PAYING，仅一个并发请求成功
        int rows = orderMapper.casUpdateStatus(orderNo, "UNPAID", "PAYING", payChannel);
        if (rows == 0) {
            PaymentOrder latest = orderMapper.selectByOrderNo(orderNo);
            if ("PAID".equals(latest.getPayStatus())) return PaymentResult.of(latest);
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID);
        }

        var gw = paymentGateway.mockPay(orderNo, order.getAmount(), payChannel);
        if (!gw.success()) {
            orderMapper.markFailed(orderNo);  // 无外层事务，失败状态立即提交
            throw new BusinessException(ErrorCode.PAY_GATEWAY_ERROR, gw.message());
        }

        // 成功路径：PAID + 流水 + 自动开卡放同一本地事务
        TransactionTemplate txTemplate = new TransactionTemplate(txManager);
        PaymentOrder paid = orderMapper.selectByOrderNo(orderNo);
        return txTemplate.execute(status -> {
            orderMapper.markPaid(orderNo, LocalDateTime.now());
            PaymentFlow flow = PaymentFlow.success(paid, gw.tradeNo(), payChannel);
            flowMapper.insert(flow);
            var card = cardService.activateByOrder(paid);
            return PaymentResult.success(paid, flow, card.getCardId());
        });
    }

    @Override
    public IPage<PaymentFlow> flows(long page, long size, String orderNo, String channel) {
        var q = Wrappers.<PaymentFlow>lambdaQuery();
        if (orderNo != null && !orderNo.isBlank()) {
            PaymentOrder o = orderMapper.selectByOrderNo(orderNo);
            q.eq(PaymentFlow::getOrderId, o == null ? -1L : o.getOrderId());
        }
        if (channel != null && !channel.isBlank()) q.eq(PaymentFlow::getPayChannel, channel);
        return flowMapper.selectPage(new Page<>(page, size), q.orderByDesc(PaymentFlow::getPayTime));
    }

    private String nextOrderNo() {
        return "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
