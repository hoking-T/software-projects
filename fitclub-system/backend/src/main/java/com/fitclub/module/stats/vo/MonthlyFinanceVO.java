package com.fitclub.module.stats.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 月度收支趋势，对应视图 v_monthly_finance */
@Data
public class MonthlyFinanceVO {
    private String statMonth;
    private BigDecimal income;
    private BigDecimal expense;
    private BigDecimal profit;
}
