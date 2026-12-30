package com.fitclub.module.checkin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fitclub.common.BusinessException;
import com.fitclub.common.ErrorCode;
import com.fitclub.common.Result;
import com.fitclub.module.audit.annotation.OperationLog;
import com.fitclub.module.checkin.dto.CheckinDTO;
import com.fitclub.module.checkin.entity.CheckinRecord;
import com.fitclub.module.checkin.service.CheckinService;
import com.fitclub.module.checkin.vo.CheckinVO;
import com.fitclub.security.DataScope;
import com.fitclub.security.DataScopeContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CheckinController {
    private final CheckinService checkinService;

    @OperationLog(module = "健身打卡", operation = "预约核销打卡")
    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @PostMapping("/api/checkins")
    public Result<CheckinVO> checkin(@Valid @RequestBody CheckinDTO dto) {
        return Result.ok(checkinService.checkin(scope().memberId(), dto));
    }

    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @GetMapping("/api/member/checkins")
    public Result<IPage<CheckinRecord>> myRecords(@RequestParam(required = false) LocalDate from,
                                                  @RequestParam(required = false) LocalDate to,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "20") long size) {
        return Result.ok(checkinService.pageMine(scope().memberId(), from, to, page, size));
    }

    @DataScope(type = DataScope.Type.MEMBER_SELF)
    @GetMapping("/api/member/checkins/summary")
    public Result<Map<String, Object>> mySummary(@RequestParam(required = false) LocalDate from,
                                                 @RequestParam(required = false) LocalDate to) {
        return Result.ok(checkinService.summary(scope().memberId(), from, to));
    }

    private DataScopeContext.Scope scope() {
        DataScopeContext.Scope s = DataScopeContext.current();
        if (s == null || s.memberId() == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return s;
    }
}
