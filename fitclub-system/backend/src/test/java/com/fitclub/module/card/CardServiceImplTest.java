package com.fitclub.module.card;

import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.module.card.mapper.MemberCardTypeMapper;
import com.fitclub.module.card.service.impl.CardServiceImpl;
import com.fitclub.module.payment.entity.PaymentOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {
    @Mock MemberCardMapper cardMapper;
    @Mock MemberCardTypeMapper typeMapper;
    @InjectMocks CardServiceImpl service;

    @Test
    void activateByOrderIsIdempotent() {
        PaymentOrder order = new PaymentOrder();
        order.setOrderId(1L);
        order.setMemberId(2L);
        order.setPaidTime(LocalDateTime.now());
        MemberCard existing = new MemberCard();
        existing.setCardId(7L);
        when(cardMapper.selectByOrderId(1L)).thenReturn(existing);

        MemberCard card = service.activateByOrder(order);
        assertEquals(7L, card.getCardId());
        verify(cardMapper, never()).insert(any(MemberCard.class));
    }

    @Test
    void activateTimesCardInitializesRemainTimes() {
        PaymentOrder order = new PaymentOrder();
        order.setOrderId(1L);
        order.setMemberId(2L);
        order.setCardTypeId(3L);
        order.setPaidTime(LocalDateTime.of(2026, 12, 28, 10, 0));
        MemberCardType type = new MemberCardType();
        type.setTypeId(3L);
        type.setCardType("TIMES");
        type.setTotalTimes(20);
        type.setPrice(new BigDecimal("800.00"));
        when(typeMapper.selectById(3L)).thenReturn(type);

        MemberCard card = service.activateByOrder(order);
        assertEquals(20, card.getRemainTimes());
        assertEquals("ACTIVE", card.getStatus());
        assertEquals(LocalDate.of(2026, 12, 28), card.getStartDate());
        verify(cardMapper).insert(card);
    }
}
