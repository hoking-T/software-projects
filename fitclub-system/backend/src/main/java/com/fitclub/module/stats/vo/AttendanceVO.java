package com.fitclub.module.stats.vo;

import lombok.Data;

/** 出勤率口径：已打卡核销预约数 ÷ 有效预约数（BOOKED/COMPLETED/NO_SHOW），散客不计 */
@Data
public class AttendanceVO {
    private long booked;
    private long checked;
    private double rate;
}
