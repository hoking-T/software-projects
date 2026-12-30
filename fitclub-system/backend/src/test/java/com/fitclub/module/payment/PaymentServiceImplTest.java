package com.fitclub.module.payment;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.mapper.MemberCardTypeMapper;
import com.fitclub.module.card.service.CardService;
import com.fitclub.module.payment.dto.PaymentOrderCreateDTO;
import com.fitclub.module.payment.entity.PaymentFlow;
import com.fitclub.module.payment.entity.PaymentOrder;
import com.fitclub.module.payment.gateway.PaymentGateway;
import com.fitclub.module.payment.mapper.PaymentFlowMapper;
import com.fitclub.module.payment.mapper.PaymentOrderMapper;
import com.fitclub.module.payment.service.impl.PaymentServiceImpl;
import com.fitclub.module.payment.vo.PaymentResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {
    @Mock PaymentOrderMapper orderMapper;
    @Mock PaymentFlowMapper flowMapper;
    @Mock MemberCardTypeMapper typeMapper;
    @Mock CardService cardService;
    @Mock PaymentGateway paymentGateway;
    @Mock PlatformTransactionManager txManager;
    @InjectMocks PaymentServiceImpl service;

    private PaymentOrder order;

    @BeforeEach
    void setUp() {
        order = new PaymentOrder();
        order.setOrderId(1L);
        order.setOrderNo("PAY001");
        order.setMemberId(2L);
        order.setCardTypeId(3L);
        order.setAmount(new BigDecimal("999.00"));
        order.setPayStatus("UNPAID");
        lenient().when(txManager.getTransaction(any(TransactionDefinition.class)))
                .thenReturn(new SimpleTransactionStatus());
    }

    @Test
    void createOrderIdempotentByKey() {
        PaymentOrderCreateDTO dto = new PaymentOrderCreateDTO();
        dto.setMemberId(2L);
        dto.setCardTypeId(3L);
        dto.setIdempotencyKey("idem-1");
        MemberCardType type = new MemberCardType();
        type.setStatus(1);
        type.setPrice(new BigDecimal("999.00"));
        when(typeMapper.selectById(3L)).thenReturn(type);
        when(orderMapper.selectOne(any())).thenReturn(order);

        PaymentOrder result = service.createOrder(dto, 9L);
        assertSame(order, result);
        verify(orderMapper, never()).insert(any(PaymentOrder.class));
    }

    @Test
    void paySuccessWritesFlowAndActivatesCard() {
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        when(orderMapper.casUpdateStatus("PAY001", "UNPAID", "PAYING", "MOCK_WECHAT")).thenReturn(1);
        when(paymentGateway.mockPay(any(), any(), any())).thenReturn(PaymentGateway.GatewayResult.ok("TRD001"));
        MemberCard card = new MemberCard();
        card.setCardId(88L);
        when(cardService.activateByOrder(any())).thenReturn(card);

        PaymentResult result = service.pay("PAY001", "idem-1", "MOCK_WECHAT");
        assertEquals("PAID", result.payStatus());
        assertEquals("TRD001", result.tradeNo());
        assertEquals(88L, result.cardId());
        verify(orderMapper).markPaid(eq("PAY001"), any());
        verify(flowMapper).insert(any(PaymentFlow.class));
        verify(cardService).activateByOrder(any());
    }

    @Test
    void duplicatePayReturnsOriginalReceipt() {
        order.setPayStatus("PAID");
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        PaymentResult result = service.pay("PAY001", "idem-1", "MOCK_WECHAT");
        assertEquals("PAID", result.payStatus());
        verify(orderMapper, never()).casUpdateStatus(any(), any(), any(), any());
    }

    @Test
    void casLoserWithPaidOrderReturnsReceipt() {
        PaymentOrder paid = new PaymentOrder();
        paid.setOrderNo("PAY001");
        paid.setPayStatus("PAID");
        // 第一次查询 UNPAID，CAS 竞争失败后第二次查询发现已被另一线程支付
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order, paid);
        when(orderMapper.casUpdateStatus("PAY001", "UNPAID", "PAYING", "MOCK_WECHAT")).thenReturn(0);

        PaymentResult result = service.pay("PAY001", "idem-1", "MOCK_WECHAT");
        assertEquals("PAID", result.payStatus());
        verify(flowMapper, never()).insert(any(PaymentFlow.class));
    }

    @Test
    void gatewayFailureMarksFailed() {
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        when(orderMapper.casUpdateStatus("PAY001", "UNPAID", "PAYING", "MOCK_WECHAT")).thenReturn(1);
        when(paymentGateway.mockPay(any(), any(), any())).thenReturn(PaymentGateway.GatewayResult.fail("模拟网关超时"));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.pay("PAY001", "idem-1", "MOCK_WECHAT"));
        assertEquals(ErrorCode.PAY_GATEWAY_ERROR, ex.getErrorCode());
        verify(orderMapper).markFailed("PAY001");
        verify(cardService, never()).activateByOrder(any());
    }

    @Test
    void missingOrderReturns404() {
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(null);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.pay("PAY001", null, null));
        assertEquals(ErrorCode.ORDER_NOT_FOUND, ex.getErrorCode());
    }
}
