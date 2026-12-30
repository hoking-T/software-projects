package com.fitclub.module.stats;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.stats.mapper.StatsMapper;
import com.fitclub.module.stats.service.impl.StatsServiceImpl;
import com.fitclub.module.stats.vo.AttendanceVO;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatsServiceImplTest {
    @Mock StatsMapper statsMapper;
    private Cache<String, Object> cache;
    private StatsServiceImpl service;

    @BeforeEach
    void setUp() {
        cache = Caffeine.newBuilder().maximumSize(10).build();
        service = new StatsServiceImpl(statsMapper, cache);
    }

    @Test
    void attendanceRateUsesCheckedOverBooked() {
        AttendanceVO att = new AttendanceVO();
        att.setBooked(200);
        att.setChecked(150);
        when(statsMapper.selectAttendance(any(), any())).thenReturn(att);
        when(statsMapper.selectMonthFinance(any())).thenReturn(null);
        when(statsMapper.selectMonthlyFinance(any(), any())).thenReturn(List.of());
        when(statsMapper.selectHotItems(any(), any(), eq(5))).thenReturn(List.of());
        when(statsMapper.selectHotEquipment(any(), any(), eq(5))).thenReturn(List.of());
        when(statsMapper.selectAttendanceDonut(any(), any())).thenReturn(List.of());

        var dashboard = service.adminDashboard(YearMonth.of(2026, 12));
        assertEquals(75.0, dashboard.getAttendanceRate());
        assertEquals(75.0, dashboard.getAttendance().getRate());
        assertEquals(BigDecimal.ZERO, dashboard.getMonthIncome());
    }

    @Test
    void dashboardCachedFor60Seconds() {
        AttendanceVO att = new AttendanceVO();
        att.setBooked(0);
        att.setChecked(0);
        when(statsMapper.selectAttendance(any(), any())).thenReturn(att);
        when(statsMapper.selectMonthFinance(any())).thenReturn(null);
        when(statsMapper.selectMonthlyFinance(any(), any())).thenReturn(List.of());
        when(statsMapper.selectHotItems(any(), any(), eq(5))).thenReturn(List.of());
        when(statsMapper.selectHotEquipment(any(), any(), eq(5))).thenReturn(List.of());
        when(statsMapper.selectAttendanceDonut(any(), any())).thenReturn(List.of());

        service.adminDashboard(YearMonth.of(2026, 12));
        service.adminDashboard(YearMonth.of(2026, 12));
        verify(statsMapper, times(1)).selectAttendance(any(), any());
    }

    @Test
    void coachAttendanceScopedToStudents() {
        AttendanceVO att = new AttendanceVO();
        att.setBooked(20);
        att.setChecked(18);
        when(statsMapper.selectCoachAttendance(eq(7L), any(), any())).thenReturn(att);
        when(statsMapper.countCoachStudents(7L)).thenReturn(12L);
        when(statsMapper.countTodayBookings(eq(7L), any())).thenReturn(3L);
        when(statsMapper.countWeekCheckins(eq(7L), any(), any())).thenReturn(9L);
        when(statsMapper.selectTodayBookingList(eq(7L), any())).thenReturn(List.of());
        when(statsMapper.selectWeekCheckinTrend(eq(7L), any(), any())).thenReturn(List.of());

        var wb = service.coachWorkbench(7L);
        assertEquals(90.0, wb.getMonthAttendanceRate());
        assertEquals(12L, wb.getStudentCount());
        assertEquals(3L, wb.getTodayBookings());
        assertEquals(9L, wb.getWeekCheckins());
    }

    @Test
    void studentOutsideCoachScopeIsForbidden() {
        when(statsMapper.existsCoachStudent(7L, 99L)).thenReturn(0);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertStudentBelongsToCoach(7L, 99L));
        assertEquals(ErrorCode.FORBIDDEN, ex.getErrorCode());
    }
}
