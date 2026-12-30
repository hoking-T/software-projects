package com.fitclub.module.finance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.module.finance.entity.FinanceExpense;

import java.time.LocalDate;

public interface FinanceService {
    IPage<FinanceExpense> page(LocalDate from, LocalDate to, long page, long size);
    FinanceExpense create(FinanceExpense expense, Long createBy);
}
