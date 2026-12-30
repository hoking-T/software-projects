package com.fitclub.module.stats.controller;

import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.Result;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.service.CheckinService;
import com.fitclub.module.stats.service.StatsService;
import com.fitclub.module.stats.vo.CoachWorkbenchVO;
import com.fitclub.module.stats.vo.DashboardVO;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;
    private final CheckinService checkinService;

    @GetMapping("/api/admin/dashboard")
    public Result<DashboardVO> adminDashboard(@RequestParam(required = false) YearMonth month) {
        return Result.ok(statsService.adminDashboard(month));
    }

    @DataScope(type = DataScope.Type.COACH_STUDENT)
    @GetMapping("/api/coach/workbench")
    public Result<CoachWorkbenchVO> coachWorkbench() {
        return Result.ok(statsService.coachWorkbench(requireScope().coachId()));
    }

    @DataScope(type = DataScope.Type.COACH_STUDENT)
    @GetMapping("/api/coach/students/bookings")
    public Result<List<Map<String, Object>>> studentBookings(@RequestParam(required = false) LocalDate date,
                                                             @RequestParam(required = false) String status) {
        return Result.ok(statsService.studentBookings(requireScope().coachId(), date, status));
    }

    /** F23：教练按学员查看历史训练记录，先校验归属关系（v_coach_student） */
    @DataScope(type = DataScope.Type.COACH_STUDENT)
    @GetMapping("/api/coach/students/{memberId}/checkins")
    public Result<List<CheckinRecord>> studentTraining(@PathVariable Long memberId,
                                                       @RequestParam(required = false) LocalDate from,
                                                       @RequestParam(required = false) LocalDate to) {
        Long coachId = requireScope().coachId();
        statsService.assertStudentBelongsToCoach(coachId, memberId);
        return Result.ok(checkinService.pageByMemberForCoach(memberId, from, to, 1, 100).getRecords());
    }

    private DataScopeContext.Scope requireScope() {
        DataScopeContext.Scope scope = DataScopeContext.current();
        if (scope == null || scope.coachId() == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return scope;
    }
}
