package com.fitclub.module.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.finance.entity.FinanceExpense;
import com.fitclub.module.finance.mapper.FinanceExpenseMapper;
import com.fitclub.module.finance.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {
    private static final Set<String> TYPES = Set.of("RENT", "MAINTENANCE", "COACH_FEE", "OTHER");
    private final FinanceExpenseMapper expenseMapper;

    @Override
    public IPage<FinanceExpense> page(LocalDate from, LocalDate to, long page, long size) {
        var q = Wrappers.<FinanceExpense>lambdaQuery();
        if (from != null) q.ge(FinanceExpense::getExpenseDate, from);
        if (to != null) q.le(FinanceExpense::getExpenseDate, to);
        return expenseMapper.selectPage(new Page<>(page, size), q.orderByDesc(FinanceExpense::getExpenseDate));
    }

    @Override
    public FinanceExpense create(FinanceExpense expense, Long createBy) {
        if (expense.getAmount() == null || expense.getAmount().signum() <= 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "支出金额必须大于 0");
        }
        if (expense.getExpenseType() == null || !TYPES.contains(expense.getExpenseType())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "支出类型非法");
        }
        if (expense.getExpenseDate() == null) expense.setExpenseDate(LocalDate.now());
        expense.setCreateBy(createBy);
        expense.setExpenseId(null);
        expenseMapper.insert(expense);
        return expense;
    }
}
