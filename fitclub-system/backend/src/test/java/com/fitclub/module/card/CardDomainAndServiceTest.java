package com.fitclub.module.card;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.card.entity.MemberCard;
import com.fitclub.module.card.entity.MemberCardType;
import com.fitclub.module.card.mapper.MemberCardMapper;
import com.fitclub.module.card.mapper.MemberCardTypeMapper;
import com.fitclub.module.card.service.impl.CardServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardDomainAndServiceTest {
    @Mock MemberCardMapper cardMapper;
    @Mock MemberCardTypeMapper typeMapper;
    @InjectMocks CardServiceImpl service;

    @Test
    void memberCardTypeCalcEndDateAndIsTimes() {
        MemberCardType period = new MemberCardType();
        period.setCardType("PERIOD");
        period.setDurationDays(30);
        assertTrue(period.isPeriodCard());
        assertFalse(period.isTimesCard());
        assertEquals(LocalDate.of(2026, 1, 30), period.calcEndDate(LocalDate.of(2026, 1, 1)));

        MemberCardType times = new MemberCardType();
        times.setCardType("TIMES");
        times.setTotalTimes(20);
        assertTrue(times.isTimesCard());
        assertFalse(times.isPeriodCard());
        assertEquals(LocalDate.of(2027, 1, 1), times.calcEndDate(LocalDate.of(2026, 1, 1)));
    }

    @Test
    void deductTimesWithCardIdAndWithout() {
        service.deductTimesIfNeeded(1L, 5L);
        verify(cardMapper).deductTimes(5L);

        MemberCard card = new MemberCard();
        card.setCardId(6L);
        card.setRemainTimes(5);
        when(cardMapper.selectValidCard(1L, LocalDate.now())).thenReturn(card);
        service.deductTimesIfNeeded(1L, null);
        verify(cardMapper).deductTimes(6L);
    }

    @Test
    void deductTimesWithoutValidCardDoesNothing() {
        when(cardMapper.selectValidCard(1L, LocalDate.now())).thenReturn(null);
        service.deductTimesIfNeeded(1L, null);
        verify(cardMapper, never()).deductTimes(anyLong());
    }

    @Test
    void pageAndTypesDelegate() {
        IPage<MemberCard> p = new Page<>(1, 20);
        when(cardMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(p);
        assertSame(p, service.page(null, 1, 20));
        assertSame(p, service.page(3L, 1, 20));

        IPage<MemberCardType> tp = new Page<>(1, 20);
        when(typeMapper.selectPage(any(), isNull())).thenReturn(tp);
        assertSame(tp, service.types(1, 20));
    }

    @Test
    void saveTypeInsertUpdateAndInvalidPrice() {
        MemberCardType t = new MemberCardType();
        t.setPrice(new BigDecimal("299"));
        service.saveType(t);
        verify(typeMapper).insert(t);
        t.setTypeId(1L);
        service.saveType(t);
        verify(typeMapper).updateById(t);
        t.setPrice(new BigDecimal("-1"));
        assertEquals(ErrorCode.VALIDATION_ERROR,
                assertThrows(BusinessException.class, () -> service.saveType(t)).getErrorCode());
    }

    @Test
    void freezeAndUnfreezeMissingCardRejected() {
        when(cardMapper.selectById(99L)).thenReturn(null);
        assertThrows(BusinessException.class, () -> service.freeze(99L));
        assertThrows(BusinessException.class, () -> service.unfreeze(99L));

        MemberCard card = new MemberCard();
        card.setCardId(1L);
        when(cardMapper.selectById(1L)).thenReturn(card);
        service.freeze(1L);
        assertEquals("FROZEN", card.getStatus());
        service.unfreeze(1L);
        assertEquals("ACTIVE", card.getStatus());
    }
}
