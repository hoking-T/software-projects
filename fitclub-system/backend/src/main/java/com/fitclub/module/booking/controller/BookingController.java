package com.fitclub.module.booking.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.Result;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.booking.dto.BookingCreateDTO;
import com.fitclub.module.booking.entity.Booking;
import com.fitclub.module.booking.service.BookingService;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @OperationLog(module = "预约管理", operation = "提交预约")
    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @PostMapping("/api/bookings")
    public Result<Booking> create(@Valid @RequestBody BookingCreateDTO dto) {
        DataScopeContext.Scope scope = requireScope();
        return Result.ok(bookingService.createBooking(scope.memberId(), dto));
    }

    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @GetMapping("/api/member/bookings")
    public Result<IPage<Booking>> myBookings(@RequestParam(required = false) String status,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "20") long size) {
        return Result.ok(bookingService.pageByMember(requireScope().memberId(), status, page, size));
    }

    @OperationLog(module = "预约管理", operation = "取消预约")
    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @DeleteMapping("/api/bookings/{bookingNo}/cancel")
    public Result<Void> cancel(@PathVariable String bookingNo, @RequestParam(required = false) String reason) {
        bookingService.cancel(bookingNo, requireScope().memberId(), reason);
        return Result.ok();
    }

    /** 教练仅查看本人时段预约；学员预约列表由 StatsController 按 DataScope 提供 */
    @DataScope(type = DataScope.Type.COACH_STUDENT)
    @GetMapping("/api/coach/bookings")
    public Result<IPage<Booking>> coachBookings(@RequestParam(required = false) LocalDate date,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "20") long size) {
        return Result.ok(bookingService.pageByCoach(requireScope().coachId(), date, page, size));
    }

    /** 会员预约前查询教练已占用时段，用于前端置灰冲突时段 */
    @GetMapping("/api/bookings/coach-slots")
    public Result<java.util.List<java.util.Map<String, Object>>> occupiedSlots(@RequestParam Long coachId,
                                                                               @RequestParam LocalDate date) {
        return Result.ok(bookingService.occupiedCoachSlots(coachId, date));
    }

    private DataScopeContext.Scope requireScope() {
        DataScopeContext.Scope scope = DataScopeContext.current();
        if (scope == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return scope;
    }
}
