package com.fitclub.module.payment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import com.fitclub.module.payment.service.impl.PaymentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceBranchesTest {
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
        order.setAmount(new BigDecimal("299"));
        order.setPayStatus("UNPAID");
    }

    @Test
    void createOrderDisabledTypeRejected() {
        PaymentOrderCreateDTO dto = new PaymentOrderCreateDTO();
        dto.setCardTypeId(3L);
        MemberCardType type = new MemberCardType();
        type.setStatus(0);
        when(typeMapper.selectById(3L)).thenReturn(type);
        assertEquals(ErrorCode.VALIDATION_ERROR,
                assertThrows(BusinessException.class, () -> service.createOrder(dto, 1L)).getErrorCode());
    }

    @Test
    void createOrderWithoutIdempotencyKeyInserts() {
        PaymentOrderCreateDTO dto = new PaymentOrderCreateDTO();
        dto.setCardTypeId(3L);
        dto.setMemberId(2L);
        MemberCardType type = new MemberCardType();
        type.setStatus(1);
        type.setPrice(new BigDecimal("299"));
        when(typeMapper.selectById(3L)).thenReturn(type);
        PaymentOrder created = service.createOrder(dto, 9L);
        assertEquals("UNPAID", created.getPayStatus());
        assertEquals(new BigDecimal("299"), created.getAmount());
        verify(orderMapper).insert(created);
    }

    @Test
    void payPayingStatusRejected() {
        order.setPayStatus("PAYING");
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        assertEquals(ErrorCode.ORDER_STATUS_INVALID,
                assertThrows(BusinessException.class, () -> service.pay("PAY001", null, null)).getErrorCode());
    }

    @Test
    void casLoserWithNonPaidStatusRejected() {
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        when(orderMapper.casUpdateStatus("PAY001", "UNPAID", "PAYING", "MOCK_ALIPAY")).thenReturn(0);
        assertEquals(ErrorCode.ORDER_STATUS_INVALID,
                assertThrows(BusinessException.class, () -> service.pay("PAY001", null, "MOCK_ALIPAY")).getErrorCode());
    }

    @Test
    void flowsWithOrderNoAndChannelFilters() {
        Page<PaymentFlow> p = new Page<>(1, 20);
        when(orderMapper.selectByOrderNo("PAY001")).thenReturn(order);
        when(flowMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(p);
        assertSame(p, service.flows(1, 20, "PAY001", "MOCK_WECHAT"));
        assertSame(p, service.flows(1, 20, "MISSING", null));
        assertSame(p, service.flows(1, 20, null, "MOCK_ALIPAY"));
    }
}
