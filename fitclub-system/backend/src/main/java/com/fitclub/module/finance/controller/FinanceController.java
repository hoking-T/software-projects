package com.fitclub.module.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.Result;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.finance.entity.FinanceExpense;
import com.fitclub.module.finance.service.FinanceService;
import com.fitclub.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class FinanceController {
    private final FinanceService financeService;

    @GetMapping("/api/admin/expenses")
    public Result<IPage<FinanceExpense>> page(@RequestParam(required = false) LocalDate from,
                                              @RequestParam(required = false) LocalDate to,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "20") long size) {
        return Result.ok(financeService.page(from, to, page, size));
    }

    @OperationLog(module = "财务支出", operation = "新增支出")
    @PostMapping("/api/admin/expenses")
    public Result<FinanceExpense> create(@RequestBody FinanceExpense expense) {
        return Result.ok(financeService.create(expense, UserContext.get() == null ? null : UserContext.get().userId()));
    }
}
