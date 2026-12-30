package com.fitclub.module.stats.mapper;

import com.fitclub.module.stats.vo.AttendanceVO;
import com.fitclub.module.stats.vo.MonthlyFinanceVO;
import com.fitclub.module.stats.vo.NameValueVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** 统计查询统一走第 3 章设计的 4 个视图与 StatsMapper.xml 聚合 SQL */
@Mapper
public interface StatsMapper {

    List<MonthlyFinanceVO> selectMonthlyFinance(@Param("from") LocalDate from, @Param("to") LocalDate to);

    MonthlyFinanceVO selectMonthFinance(@Param("month") String month);

    List<NameValueVO> selectHotItems(@Param("from") LocalDate from, @Param("to") LocalDate to, @Param("limit") int limit);

    List<NameValueVO> selectHotEquipment(@Param("from") LocalDate from, @Param("to") LocalDate to, @Param("limit") int limit);

    AttendanceVO selectAttendance(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** 教练本人名下学员的出勤率（强制 coach_id 范围） */
    AttendanceVO selectCoachAttendance(@Param("coachId") Long coachId,
                                       @Param("from") LocalDate from, @Param("to") LocalDate to);

    List<NameValueVO> selectAttendanceDonut(@Param("from") LocalDate from, @Param("to") LocalDate to);

    long countActiveMembers();

    long countCoachStudents(@Param("coachId") Long coachId);

    long countTodayBookings(@Param("coachId") Long coachId, @Param("date") LocalDate date);

    long countWeekCheckins(@Param("coachId") Long coachId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    List<NameValueVO> selectWeekCheckinTrend(@Param("coachId") Long coachId,
                                             @Param("from") LocalDate from, @Param("to") LocalDate to);

    List<Map<String, Object>> selectTodayBookingList(@Param("coachId") Long coachId, @Param("date") LocalDate date);

    /** 判断学员是否归属指定教练（v_coach_student 应用层强制校验，防越权） */
    int existsCoachStudent(@Param("coachId") Long coachId, @Param("memberId") Long memberId);

    List<Map<String, Object>> selectStudentBookings(@Param("coachId") Long coachId,
                                                    @Param("date") LocalDate date,
                                                    @Param("status") String status);
}
