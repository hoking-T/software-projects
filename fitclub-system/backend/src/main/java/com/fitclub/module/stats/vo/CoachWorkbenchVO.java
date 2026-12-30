package com.fitclub.module.stats.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/** 教练工作台（F24） */
@Data
@Builder
public class CoachWorkbenchVO {
    private long studentCount;
    private long todayBookings;
    private long weekCheckins;
    private double monthAttendanceRate;
    private List<Map<String, Object>> todayBookingList;
    private List<NameValueVO> weekCheckinTrend;
    private AttendanceVO attendance;
}
