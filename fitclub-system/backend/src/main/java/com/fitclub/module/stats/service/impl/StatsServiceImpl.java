package com.fitclub.module.stats.service.impl;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.module.stats.mapper.StatsMapper;
import com.fitclub.module.stats.service.StatsService;
import com.fitclub.module.stats.vo.AttendanceVO;
import com.fitclub.module.stats.vo.CoachWorkbenchVO;
import com.fitclub.module.stats.vo.DashboardVO;
import com.fitclub.module.stats.vo.MonthlyFinanceVO;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/** 对应《系统实现及部署报告》代码 4-15：口径以视图为准 + Caffeine 60 秒缓存 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final StatsMapper statsMapper;
    private final Cache<String, Object> statsCache;

    @Override
    @SuppressWarnings("unchecked")
    public DashboardVO adminDashboard(YearMonth month) {
        YearMonth m = month == null ? YearMonth.now() : month;
        String key = "dashboard:" + m;
        return (DashboardVO) statsCache.get(key, k -> {
            LocalDate from = m.minusMonths(5).atDay(1);
            LocalDate to = m.atEndOfMonth();
            LocalDate monthFrom = m.atDay(1);

            List<MonthlyFinanceVO> finance = statsMapper.selectMonthlyFinance(from, to);
            MonthlyFinanceVO current = statsMapper.selectMonthFinance(m.toString());
            BigDecimal income = current == null ? BigDecimal.ZERO : nvl(current.getIncome());
            BigDecimal expense = current == null ? BigDecimal.ZERO : nvl(current.getExpense());
            AttendanceVO att = calc(monthFrom, to);

            return DashboardVO.builder()
                    .month(m.toString())
                    .activeMembers(statsMapper.countActiveMembers())
                    .monthIncome(income)
                    .monthExpense(expense)
                    .monthProfit(income.subtract(expense))
                    .attendance(att)
                    .attendanceRate(att.getRate())
                    .finance(finance)
                    .hotItems(statsMapper.selectHotItems(monthFrom, to, 5))
                    .hotEquipment(statsMapper.selectHotEquipment(monthFrom, to, 5))
                    .attendanceDonut(statsMapper.selectAttendanceDonut(monthFrom, to))
                    .build();
        });
    }

    @Override
    public CoachWorkbenchVO coachWorkbench(Long coachId) {
        LocalDate today = LocalDate.now();
        LocalDate weekFrom = today.minusDays(6);
        LocalDate monthFrom = today.withDayOfMonth(1);
        AttendanceVO att = statsMapper.selectCoachAttendance(coachId, monthFrom, today);
        double rate = att.getBooked() == 0 ? 0.0
                : BigDecimal.valueOf(att.getChecked() * 100.0 / att.getBooked())
                    .setScale(1, RoundingMode.HALF_UP).doubleValue();
        att.setRate(rate);
        return CoachWorkbenchVO.builder()
                .studentCount(statsMapper.countCoachStudents(coachId))
                .todayBookings(statsMapper.countTodayBookings(coachId, today))
                .weekCheckins(statsMapper.countWeekCheckins(coachId, weekFrom, today))
                .monthAttendanceRate(att.getRate())
                .attendance(att)
                .todayBookingList(statsMapper.selectTodayBookingList(coachId, today))
                .weekCheckinTrend(statsMapper.selectWeekCheckinTrend(coachId, weekFrom, today))
                .build();
    }

    @Override
    public List<Map<String, Object>> studentBookings(Long coachId, LocalDate date, String status) {
        return statsMapper.selectStudentBookings(coachId, date, status);
    }

    @Override
    public void assertStudentBelongsToCoach(Long coachId, Long memberId) {
        if (statsMapper.existsCoachStudent(coachId, memberId) == 0) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }

    private AttendanceVO calc(LocalDate from, LocalDate to) {
        AttendanceVO att = statsMapper.selectAttendance(from, to);
        double rate = att.getBooked() == 0 ? 0.0
                : BigDecimal.valueOf(att.getChecked() * 100.0 / att.getBooked())
                    .setScale(1, RoundingMode.HALF_UP).doubleValue();
        att.setRate(rate);
        return att;
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
