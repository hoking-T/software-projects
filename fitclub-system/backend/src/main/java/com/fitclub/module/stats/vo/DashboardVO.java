package com.fitclub.module.stats.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 管理员统计看板（F25） */
@Data
@Builder
public class DashboardVO {
    private String month;
    private long activeMembers;
    private BigDecimal monthIncome;
    private BigDecimal monthExpense;
    private BigDecimal monthProfit;
    private double attendanceRate;
    private List<MonthlyFinanceVO> finance;
    private List<NameValueVO> hotItems;
    private List<NameValueVO> hotEquipment;
    private AttendanceVO attendance;
    private List<NameValueVO> attendanceDonut;
}
