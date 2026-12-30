package com.fitclub.module.stats.service;

import com.fitclub.module.stats.vo.CoachWorkbenchVO;
import com.fitclub.module.stats.vo.DashboardVO;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface StatsService {
    /** 管理员统计看板（F25），按统计月份缓存 60 秒 */
    DashboardVO adminDashboard(YearMonth month);

    /** 教练工作台（F24），实时查询且强制本人学员范围 */
    CoachWorkbenchVO coachWorkbench(Long coachId);

    /** 教练查看本人名下学员预约（F22） */
    List<Map<String, Object>> studentBookings(Long coachId, LocalDate date, String status);

    /** 校验学员是否归属指定教练，否则 403 */
    void assertStudentBelongsToCoach(Long coachId, Long memberId);
}
