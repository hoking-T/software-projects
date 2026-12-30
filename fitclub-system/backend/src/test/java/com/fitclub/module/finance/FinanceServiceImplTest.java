package com.fitclub.module.finance;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.finance.entity.FinanceExpense;
import com.fitclub.module.finance.mapper.FinanceExpenseMapper;
import com.fitclub.module.finance.service.impl.FinanceServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinanceServiceImplTest {
    @Mock FinanceExpenseMapper expenseMapper;
    @InjectMocks FinanceServiceImpl service;

    @Test
    void createValidExpense() {
        FinanceExpense e = new FinanceExpense();
        e.setAmount(new BigDecimal("1200.00"));
        e.setExpenseType("RENT");
        FinanceExpense result = service.create(e, 1L);
        assertEquals(1L, result.getCreateBy());
        assertEquals(LocalDate.now(), result.getExpenseDate());
        verify(expenseMapper).insert(e);
    }

    @Test
    void createInvalidAmountOrTypeRejected() {
        FinanceExpense e = new FinanceExpense();
        e.setAmount(BigDecimal.ZERO);
        e.setExpenseType("RENT");
        assertEquals(ErrorCode.VALIDATION_ERROR,
                assertThrows(BusinessException.class, () -> service.create(e, 1L)).getErrorCode());
        e.setAmount(new BigDecimal("10"));
        e.setExpenseType("UNKNOWN");
        assertEquals(ErrorCode.VALIDATION_ERROR,
                assertThrows(BusinessException.class, () -> service.create(e, 1L)).getErrorCode());
    }

    @Test
    void pageWithDateFilters() {
        IPage<FinanceExpense> p = new Page<>(1, 10);
        when(expenseMapper.selectPage(any(), any())).thenReturn(p);
        assertSame(p, service.page(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 1, 10));
        assertSame(p, service.page(null, null, 1, 10));
    }
}
