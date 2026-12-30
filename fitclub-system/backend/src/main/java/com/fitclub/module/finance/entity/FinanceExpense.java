package com.fitclub.module.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("finance_expense")
public class FinanceExpense {
    @TableId
    private Long expenseId;
    private String expenseType;   // RENT / MAINTENANCE / COACH_FEE / OTHER
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String remark;
    private Long createBy;
    private LocalDateTime createTime;
}
